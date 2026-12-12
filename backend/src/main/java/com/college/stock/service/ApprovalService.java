package com.college.stock.service;

import com.college.stock.dto.DecisionDto;
import com.college.stock.entity.*;
import com.college.stock.enums.RequestStatus;
import com.college.stock.exception.InvalidRequestStateException;
import com.college.stock.exception.NotFoundException;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.RequestStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ApprovalService {

    private final RequestRepository requestRepo;
    private final CurrentUser currentUser;
    private final NotificationService notificationService;
    private final AuditService audit;

    public ApprovalService(RequestRepository requestRepo, CurrentUser currentUser,
            NotificationService notificationService, AuditService audit) {
        this.requestRepo = requestRepo;
        this.currentUser = currentUser;
        this.notificationService = notificationService;
        this.audit = audit;
    }

    @Transactional
    public void decide(Integer requestId, DecisionDto dto) { // Changed to Integer
        Request req = requestRepo.findByIdForUpdate(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        if (req.getStatus() != RequestStatus.CONSOLIDATED_BY_IETW) {
            throw new InvalidRequestStateException("Request is not available for GSSSR review");
        }

        RequestStatus nextStatus;
        String defaultRemark;

        switch (dto.decision()) {
            case "approve" -> {
                nextStatus = RequestStatus.APPROVED_BY_GSSSR;
                defaultRemark = "The request has been fully approved. IETW may now distribute.";
            }
            case "partial" -> {
                nextStatus = RequestStatus.PARTIALLY_APPROVED_BY_GSSSR;
                defaultRemark = "The request has been partially approved. IETW must now distribute the approved quantities.";
            }
            case "reject" -> {
                nextStatus = RequestStatus.REJECTED_BY_GSSSR;
                defaultRemark = "After careful review, the request has not been approved.";
            }
            default -> throw new InvalidRequestStateException("Unknown decision: " + dto.decision());
        }

        RequestStateMachine.validate(req.getStatus(), nextStatus);

        for (RequestItem ri : req.getItems()) {
            BigDecimal approvedQty = switch (dto.decision()) {
                case "reject" -> BigDecimal.ZERO;
                case "partial" -> BigDecimal.valueOf(dto.approvedQty().getOrDefault(ri.getId().longValue(), 0)); // Converted
                                                                                                                 // to
                                                                                                                 // Long
                                                                                                                 // for
                                                                                                                 // the
                                                                                                                 // Map
                default -> ri.getIetwRecommendedQty();
            };
            if (approvedQty.compareTo(ri.getIetwRecommendedQty()) > 0) {
                throw new InvalidRequestStateException("Approved qty cannot exceed IETW recommendation");
            }
            ri.setGsssrApprovedQty(approvedQty);
        }

        String finalRemark = dto.remarks() != null && !dto.remarks().isBlank()
                ? dto.remarks() + "\n\n" + defaultRemark
                : defaultRemark;

        req.setStatus(nextStatus);
        req.setGsssrRemarks(finalRemark);
        req.setGsssrApprovedBy(currentUser.get());
        req.setGsssrApprovedAt(LocalDateTime.now());

        // Rejection logic: Re-open source requests using the comma-separated string
        if (nextStatus == RequestStatus.REJECTED_BY_GSSSR && req.getSourceRequestIds() != null
                && !req.getSourceRequestIds().isEmpty()) {
            List<Integer> sourceIds = Arrays.stream(req.getSourceRequestIds().split(","))
                    .map(Integer::valueOf) // Changed to Integer
                    .toList();

            for (Integer srcId : sourceIds) { // Changed to Integer
                Request src = requestRepo.findById(srcId).orElse(null);
                if (src != null && src.getStatus() == RequestStatus.CONSOLIDATED) {
                    src.setStatus(RequestStatus.PENDING_IETW);
                    src.setIsConsolidated(false);
                    src.setIetwProcessedBy(null);
                    src.setIetwProcessedAt(null);
                    requestRepo.save(src);
                }
            }
        }

        notificationService.notifyStakeholders(req.getId(), finalRemark, "GSSSR Decision");
        audit.log("GSSSR marked request " + req.getRequestNo() + " as " + nextStatus);
    }
}