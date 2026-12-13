package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.enums.*;
import com.college.stock.exception.InvalidRequestStateException;
import com.college.stock.exception.NotFoundException;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.RequestNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ConsolidationService {

    private final RequestRepository requestRepo;
    private final DepartmentRepository deptRepo;
    private final ItemRepository itemRepo;
    private final RequestNoGenerator noGen;
    private final CurrentUser currentUser;
    private final AuditService audit;

    public ConsolidationService(RequestRepository requestRepo, DepartmentRepository deptRepo, ItemRepository itemRepo, RequestNoGenerator noGen,
            CurrentUser currentUser, AuditService audit) {
        this.requestRepo = requestRepo;
        this.deptRepo = deptRepo;
        this.itemRepo = itemRepo;
        this.noGen = noGen;
        this.currentUser = currentUser;
        this.audit = audit;
    }

    @Transactional
    public Request consolidateAll(String remarks) {
        List<Request> pending = requestRepo.findPendingDepartmentRequests();
        if (pending.isEmpty())
            throw new InvalidRequestStateException("No pending requests to consolidate");
        if (pending.stream().anyMatch(r -> r.getDepartment().getCode().equals("ADMIN")))
            throw new InvalidRequestStateException("Consolidated request cannot be consolidated again");

        // Preserve each department's requested quantities for later proportional distribution.
        Map<Integer, BigDecimal> aggregated = new TreeMap<>();
        List<Integer> sourceIds = new ArrayList<>();

        for (Request req : pending) {
            sourceIds.add(req.getId());
            for (RequestItem ri : req.getItems()) {
                BigDecimal recommended=ri.getIetwRecommendedQty()==null?BigDecimal.ZERO:ri.getIetwRecommendedQty();
                aggregated.merge(ri.getItem().getId(), recommended, BigDecimal::add);
            }
        }

        Department adminDept = deptRepo.findByCode("ADMIN")
                .orElseThrow(() -> new NotFoundException("ADMIN dept missing"));
        if(aggregated.isEmpty())throw new InvalidRequestStateException("Nothing was recommended for consolidation");

        // 2. Create consolidated request
        Request consolidated = new Request();
        consolidated.setRequestNo(noGen.next());
        consolidated.setDepartment(adminDept);
        consolidated.setRequestedBy(currentUser.get());
        consolidated.setPurpose(remarks==null||remarks.isBlank()?"Consolidated request from multiple departments":remarks.trim());
        consolidated.setStatus(RequestStatus.CONSOLIDATED_BY_IETW);
        consolidated.setIetwRemarks(remarks);
        consolidated.setIetwProcessedBy(currentUser.get());
        consolidated.setIetwProcessedAt(LocalDateTime.now());
        consolidated.setIsConsolidated(true);

        // Save as comma-separated string
        String sourceIdsStr = sourceIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        consolidated.setSourceRequestIds(sourceIdsStr);

        consolidated.setConsolidatedBy(currentUser.get().getId()); // Convert Integer to Long for the DB
        consolidated.setConsolidatedAt(LocalDateTime.now());

        consolidated = requestRepo.save(consolidated);

        // 3. Create items
        for (Map.Entry<Integer, BigDecimal> e : aggregated.entrySet()) {
            RequestItem ri = new RequestItem();
            ri.setRequest(consolidated);
            ri.setItem(itemRepo.findById(e.getKey()).orElseThrow(() -> new NotFoundException("Item not found")));
            ri.setRequestedQuantity(e.getValue());
            ri.setIetwRecommendedQty(e.getValue());
            ri.setJustification("Aggregated from multiple department requests");
            consolidated.getItems().add(ri);
        }
        consolidated.setDepartment(adminDept);
        consolidated = requestRepo.save(consolidated);
        // 4. Mark source requests as consolidated
        for (Request src : pending) {
            src.setStatus(RequestStatus.CONSOLIDATED);
            src.setIetwProcessedBy(currentUser.get());
            src.setIetwProcessedAt(LocalDateTime.now());
            src.setIsConsolidated(true);
        }

        requestRepo.saveAll(pending);
        audit.log("Consolidated all pending into " + consolidated.getRequestNo());

        return consolidated;
    }
}
