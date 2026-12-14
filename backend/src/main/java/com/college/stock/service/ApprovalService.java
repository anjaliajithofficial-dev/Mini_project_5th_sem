// src/main/java/com/college/stock/service/ApprovalService.java
package com.college.stock.service;

import com.college.stock.entity.Request;
import com.college.stock.entity.RequestItem;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.repo.RequestRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ApprovalService {

    public enum Decision { APPROVE, PARTIAL, REJECT }

    private final RequestRepository requests;
    private final TocEventPublisher toc;

    public ApprovalService(RequestRepository requests, TocEventPublisher toc) {
        this.requests = requests;
        this.toc = toc;
    }

    @Transactional
    public Request decide(Long requestId, Decision decision,
                          Map<Long, Integer> approvedQtyByItem, String remarks) {

        Request r = requests.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (r.getStatus() != RequestStatus.CONSOLIDATED_BY_IETW) {
            throw new RuntimeException("Request is not awaiting GSSSR decision");
        }

        r.setRemarks(remarks);
        String action;

        switch (decision) {
            case APPROVE -> {
                for (RequestItem ri : r.getItems()) {
                    ri.setApprovedQty(ri.getRequestedQty());
                }
                r.setStatus(RequestStatus.APPROVED_BY_GSSSR);
                action = "REQUEST_APPROVED";
            }
            case PARTIAL -> {
                for (RequestItem ri : r.getItems()) {
                    int approved = approvedQtyByItem.getOrDefault(ri.getItem().getId(), 0);
                    if (approved < 0 || approved > ri.getRequestedQty()) {
                        throw new RuntimeException(
                                "Invalid approved qty for item " + ri.getItem().getId());
                    }
                    ri.setApprovedQty(approved);
                }
                r.setStatus(RequestStatus.PARTIALLY_APPROVED_BY_GSSSR);
                action = "REQUEST_PARTIALLY_APPROVED";
            }
            case REJECT -> {
                r.setStatus(RequestStatus.REJECTED_BY_GSSSR);

                // Hidden rejection: reopen source requests so the department sees Pending
                if (r.getSourceRequestIds() != null && !r.getSourceRequestIds().isBlank()) {
                    Arrays.stream(r.getSourceRequestIds().split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(Long::valueOf)
                            .map(id -> requests.findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .forEach(src -> {
                                src.setStatus(RequestStatus.PENDING_IETW);
                                requests.save(src);
                            });
                }
                action = "REQUEST_REJECTED";
            }
            default -> throw new IllegalStateException("Unknown decision");
        }

        r = requests.save(r);

        List<Long> sourceIds = (r.getSourceRequestIds() == null
                || r.getSourceRequestIds().isBlank())
                ? List.of()
                : Arrays.stream(r.getSourceRequestIds().split(","))
                        .map(Long::valueOf)
                        .toList();

        toc.publish(action, "Request", r.getId(),
                Map.of("status", r.getStatus().name(),
                       "sourceRequestIds", sourceIds));

        return r;
    }
}