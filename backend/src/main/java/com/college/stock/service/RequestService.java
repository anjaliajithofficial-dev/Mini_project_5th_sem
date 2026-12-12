package com.college.stock.service;

import com.college.stock.dto.*;
import com.college.stock.entity.*;
import com.college.stock.enums.*;
import com.college.stock.exception.NotFoundException;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.RequestNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {

    private final RequestRepository requestRepo;
    private final ItemRepository itemRepo;
    private final RequestNoGenerator noGen;
    private final CurrentUser currentUser;
    private final AuditService audit;

    public RequestService(RequestRepository requestRepo, ItemRepository itemRepo, RequestNoGenerator noGen,
            CurrentUser currentUser, AuditService audit) {
        this.requestRepo = requestRepo;
        this.itemRepo = itemRepo;
        this.noGen = noGen;
        this.currentUser = currentUser;
        this.audit = audit;
    }

    @Transactional
    public Request create(NewRequestDto dto) {
        User user = currentUser.get();
        Request request = new Request();
        request.setRequestNo(noGen.next());
        request.setDepartment(user.getDepartment());
        request.setRequestedBy(user);
        request.setPurpose(dto.purpose());
        request.setStatus(RequestStatus.PENDING_IETW);

        for (LineDto line : dto.lines()) {
            Item item = itemRepo.findById(line.itemId()).orElseThrow(() -> new NotFoundException("Item not found"));
            RequestItem ri = new RequestItem();
            ri.setRequest(request);
            ri.setItem(item);
            ri.setRequestedQuantity(line.quantity());
            ri.setJustification(line.justification());
            request.getItems().add(ri);
        }

        Request saved = requestRepo.save(request);
        audit.log("Created request " + saved.getRequestNo());
        return saved;
    }

    public List<Request> listForDepartment() {
        return requestRepo.findByDepartment(currentUser.get().getDepartment().getId());
    }
}