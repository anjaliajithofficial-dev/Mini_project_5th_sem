package com.college.stock.service;

import com.college.stock.dto.AllocationDto;
import com.college.stock.entity.*;
import com.college.stock.enums.*;
import com.college.stock.exception.*;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AllocationService {

    private final RequestRepository requestRepo;
    private final RequestItemRepository requestItemRepo;
    private final ItemRepository itemRepo;
    private final DepartmentRepository deptRepo;
    private final DepartmentInventoryRepository deptInvRepo;
    private final StockService stockService;
    private final CurrentUser currentUser;

    public AllocationService(RequestRepository requestRepo,
            RequestItemRepository requestItemRepo,
            ItemRepository itemRepo,
            DepartmentRepository deptRepo,
            DepartmentInventoryRepository deptInvRepo,
            StockService stockService,
            CurrentUser currentUser) {
        this.requestRepo = requestRepo;
        this.requestItemRepo = requestItemRepo;
        this.itemRepo = itemRepo;
        this.deptRepo = deptRepo;
        this.deptInvRepo = deptInvRepo;
        this.stockService = stockService;
        this.currentUser = currentUser;
    }

    @Transactional
    public void distribute(Integer consolidatedId, AllocationDto dto) {
        Request consolidated = requestRepo.findById(consolidatedId)
                .orElseThrow(() -> new NotFoundException("Request not found"));

        if (consolidated.getStatus() != RequestStatus.APPROVED_BY_GSSSR
                && consolidated.getStatus() != RequestStatus.PARTIALLY_APPROVED_BY_GSSSR) {
            throw new InvalidRequestStateException("Not approved for distribution");
        }

        List<Request> sources = new ArrayList<>();
        if (consolidated.getSourceRequestIds() != null && !consolidated.getSourceRequestIds().isEmpty()) {
            for (String s : consolidated.getSourceRequestIds().split(",")) {
                requestRepo.findById(Integer.parseInt(s.trim())).ifPresent(sources::add);
            }
        }
        if (sources.isEmpty())
            throw new InvalidRequestStateException("No source requests");

        // allocation: itemId -> sourceRequestId -> qty
        for (Map.Entry<Integer, Map<Integer, Integer>> e : dto.allocation().entrySet()) {
            Integer itemId = e.getKey();
            for (Request src : sources) {
                Integer qty = e.getValue().get(src.getId());
                if (qty == null || qty <= 0)
                    continue;

                RequestItem srcItem = requestItemRepo
                        .findByRequestIdAndItemId(src.getId(), itemId)
                        .orElseThrow(() -> new InvalidRequestStateException(
                                src.getDepartment().getName() + " did not request this item"));

                stockService.record(itemId, TxnType.OUTWARD, BigDecimal.valueOf(qty),
                        "Issued to " + src.getDepartment().getName(), srcItem.getId());

                upsertDeptInv(src.getDepartment().getId(), itemId, qty);

                srcItem.setGsssrApprovedQty(BigDecimal.valueOf(qty));
                srcItem.setIssuedQuantity(BigDecimal.valueOf(qty));
            }
        }

        for (Request src : sources) {
            src.setStatus(RequestStatus.ISSUED);
            src.setAdminIssuedBy(currentUser.get());
            src.setAdminIssuedAt(LocalDateTime.now());
        }
        consolidated.setStatus(RequestStatus.ISSUED);
        consolidated.setAdminIssuedBy(currentUser.get());
        consolidated.setAdminIssuedAt(LocalDateTime.now());
    }

    private void upsertDeptInv(Integer deptId, Integer itemId, int qty) {
        DepartmentItemId id = new DepartmentItemId(deptId, itemId);
        DepartmentInventory inv = deptInvRepo.findById(id).orElseGet(() -> {
            DepartmentInventory n = new DepartmentInventory();
            n.setId(id);
            // REQUIRED: @MapsId needs both sides non-null
            n.setDepartment(deptRepo.getReferenceById(deptId));
            n.setItem(itemRepo.getReferenceById(itemId));
            n.setQuantity(BigDecimal.ZERO);
            return n;
        });
        inv.setQuantity(inv.getQuantity().add(BigDecimal.valueOf(qty)));
        inv.setUpdatedAt(LocalDateTime.now());
        deptInvRepo.save(inv);
    }
}