// src/main/java/com/college/stock/service/ConsolidationService.java
package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.repo.DepartmentRepository;
import com.college.stock.repo.ItemRepository;
import com.college.stock.repo.RequestRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsolidationService {

    private final RequestRepository requests;
    private final ItemRepository items;
    private final DepartmentRepository departments;
    private final TocEventPublisher toc;

    public ConsolidationService(RequestRepository requests,
                                ItemRepository items,
                                DepartmentRepository departments,
                                TocEventPublisher toc) {
        this.requests = requests;
        this.items = items;
        this.departments = departments;
        this.toc = toc;
    }

    @Transactional
    public Request consolidateAll(User ietwUser) {
        List<Request> pending = requests.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING_IETW);
        if (pending.isEmpty()) {
            throw new RuntimeException("No pending requests to consolidate");
        }

        Department adminDept = departments.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("ADMIN department missing"));

        // Aggregate every item across all pending requests
        Map<Long, Integer> aggregate = new LinkedHashMap<>();
        for (Request r : pending) {
            for (RequestItem ri : r.getItems()) {
                aggregate.merge(ri.getItem().getId(), ri.getRequestedQty(), Integer::sum);
            }
        }

        Request consolidated = Request.builder()
                .department(adminDept)
                .createdBy(ietwUser)
                .status(RequestStatus.CONSOLIDATED_BY_IETW)
                .remarks("Consolidated from " + pending.size() + " request(s)")
                .sourceRequestIds(pending.stream()
                        .map(r -> r.getId().toString())
                        .collect(Collectors.joining(",")))
                .build();

        aggregate.forEach((itemId, total) -> {
            Item item = items.findById(itemId).orElseThrow();
            consolidated.addItem(RequestItem.builder()
                    .item(item)
                    .requestedQty(total)
                    .build());
        });

        consolidated = requests.save(consolidated);

        for (Request r : pending) {
            r.setStatus(RequestStatus.CONSOLIDATED);
            requests.save(r);
        }

        List<Long> sourceIds = pending.stream().map(Request::getId).toList();

        toc.publish("REQUEST_CONSOLIDATED", "Request", consolidated.getId(),
                Map.of("sourceRequestIds", sourceIds,
                       "itemCount", consolidated.getItems().size()));

        return consolidated;
    }
}