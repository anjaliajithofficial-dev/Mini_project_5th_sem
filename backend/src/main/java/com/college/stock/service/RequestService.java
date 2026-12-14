// src/main/java/com/college/stock/service/RequestService.java
package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.repo.ItemRepository;
import com.college.stock.repo.RequestRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class RequestService {

    private final RequestRepository requests;
    private final ItemRepository items;
    private final TocEventPublisher toc;

    public RequestService(RequestRepository requests, ItemRepository items, TocEventPublisher toc) {
        this.requests = requests;
        this.items = items;
        this.toc = toc;
    }

    public List<Request> byDepartment(Long deptId) {
        return requests.findByDepartmentIdOrderByCreatedAtDesc(deptId);
    }

    public List<Request> pending() {
        return requests.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING_IETW);
    }

    public List<Request> byStatus(RequestStatus s) {
        return requests.findByStatusOrderByCreatedAtDesc(s);
    }

    @Transactional
    public Request create(Department dept, User by, Map<Long, Integer> itemQty, String remarks) {
        Request r = Request.builder()
                .department(dept)
                .createdBy(by)
                .status(RequestStatus.PENDING_IETW)
                .remarks(remarks)
                .build();

        itemQty.forEach((itemId, qty) -> {
            Item item = items.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("Item " + itemId + " not found"));
            r.addItem(RequestItem.builder().item(item).requestedQty(qty).build());
        });

        r = requests.save(r);

        toc.publish("REQUEST_CREATED", "Request", r.getId(),
                Map.of("itemCount", r.getItems().size(),
                       "department", dept.getName()));

        return r;
    }
}