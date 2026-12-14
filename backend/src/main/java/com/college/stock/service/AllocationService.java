// src/main/java/com/college/stock/service/AllocationService.java
package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.entity.enums.TxnType;
import com.college.stock.repo.DepartmentInventoryRepository;
import com.college.stock.repo.RequestRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;

@Service
public class AllocationService {

    private final RequestRepository requests;
    private final StockService stock;
    private final DepartmentInventoryRepository inventory;
    private final TocEventPublisher toc;

    public AllocationService(RequestRepository requests,
                             StockService stock,
                             DepartmentInventoryRepository inventory,
                             TocEventPublisher toc) {
        this.requests = requests;
        this.stock = stock;
        this.inventory = inventory;
        this.toc = toc;
    }

    @Transactional
    public Request issue(Long requestId, User by) {
        Request r = requests.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (r.getStatus() != RequestStatus.APPROVED_BY_GSSSR
                && r.getStatus() != RequestStatus.PARTIALLY_APPROVED_BY_GSSSR) {
            throw new RuntimeException("Request is not ready for issue");
        }

        boolean consolidated = r.getSourceRequestIds() != null
                && !r.getSourceRequestIds().isBlank();

        for (RequestItem ri : r.getItems()) {
            int approved = ri.getApprovedQty() == null ? 0 : ri.getApprovedQty();
            if (approved <= 0) continue;

            // 1. Decrement central stock (records a StockTransaction OUTWARD)
            stock.record(ri.getItem().getId(), TxnType.OUTWARD, approved, by,
                    "Issued for request #" + r.getId());
            ri.setIssuedQty(approved);

            // 2. Credit the destination department's inventory.
            //    - For a DIRECT request: the requesting department gets the stock.
            //    - For a CONSOLIDATED request: distribute back to the original
            //      departments proportionally to what they requested.
            if (consolidated) {
                creditSourceDepartments(ri);
            } else {
                Department dept = r.getDepartment();
                if (dept != null) {
                    credit(dept, ri.getItem(), approved);
                }
            }
        }

        r.setStatus(RequestStatus.ISSUED);
        r = requests.save(r);

        toc.publish("STOCK_ISSUED", "Request", r.getId(),
                Map.of("status", r.getStatus().name(),
                       "itemCount", r.getItems().size()));

        return r;
    }

    /**
     * For a consolidated request we don't know which department each aggregated
     * line came from, so we replay the merge: walk the source requests and split
     * the issued quantity proportionally to each source request's original ask.
     */
    private void creditSourceDepartments(RequestItem consolidatedLine) {
        int totalApproved = consolidatedLine.getIssuedQty() == null
                ? 0 : consolidatedLine.getIssuedQty();
        if (totalApproved <= 0) return;

        // Sum of what every source request asked for this item
        int totalRequested = 0;
        java.util.List<Request> sources = Arrays.stream(
                        consolidatedLine.getRequest().getSourceRequestIds().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .map(id -> requests.findById(id).orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();

        for (Request src : sources) {
            for (RequestItem sri : src.getItems()) {
                if (sri.getItem().getId().equals(consolidatedLine.getItem().getId())) {
                    totalRequested += sri.getRequestedQty();
                }
            }
        }
        if (totalRequested == 0) return;

        // Integer split with "largest remainder" so nothing is lost
        int allocated = 0;
        int lastIdx = -1;
        for (int i = 0; i < sources.size(); i++) {
            Request src = sources.get(i);
            if (src.getDepartment() == null) continue;

            int asked = 0;
            for (RequestItem sri : src.getItems()) {
                if (sri.getItem().getId().equals(consolidatedLine.getItem().getId())) {
                    asked += sri.getRequestedQty();
                }
            }
            if (asked == 0) continue;

            int share = (int) Math.floor((double) totalApproved * asked / totalRequested);
            if (share > 0) {
                credit(src.getDepartment(), consolidatedLine.getItem(), share);
                allocated += share;
            }
            lastIdx = i;
        }

        // Hand any rounding remainder to the last credited source
        if (lastIdx >= 0 && allocated < totalApproved) {
            Request last = sources.get(lastIdx);
            if (last.getDepartment() != null) {
                credit(last.getDepartment(), consolidatedLine.getItem(),
                       totalApproved - allocated);
            }
        }
    }

    private void credit(Department dept, Item item, int qty) {
        DepartmentInventory inv = inventory
                .findByDepartmentIdAndItemId(dept.getId(), item.getId())
                .orElseGet(() -> DepartmentInventory.builder()
                        .department(dept).item(item).quantity(0).build());
        inv.setQuantity(inv.getQuantity() + qty);
        inventory.save(inv);
    }
}