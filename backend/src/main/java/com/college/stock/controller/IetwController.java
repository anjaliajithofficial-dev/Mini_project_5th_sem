// IetwController.java
package com.college.stock.web;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.entity.enums.TxnType;
import com.college.stock.repo.*;
import com.college.stock.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ietw")
public class IetwController {

    private final UserRepository users;
    private final ItemRepository items;
    private final RequestService requestService;
    private final ConsolidationService consolidation;
    private final AllocationService allocation;
    private final StockService stockService;

    public IetwController(UserRepository users, ItemRepository items,
                          RequestService requestService, ConsolidationService consolidation,
                          AllocationService allocation, StockService stockService) {
        this.users = users; this.items = items; this.requestService = requestService;
        this.consolidation = consolidation; this.allocation = allocation;
        this.stockService = stockService;
    }

    private User me(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }

    @GetMapping("/items")
    public List<Item> items() { return items.findAll(); }

    @GetMapping("/requests/pending")
    public List<Request> pending() { return requestService.pending(); }

    @GetMapping("/requests/consolidated")
    public List<Request> consolidated() {
        return requestService.byStatus(RequestStatus.CONSOLIDATED_BY_IETW);
    }

    @GetMapping("/requests/approved")
    public List<Request> approved() {
        return requestService.byStatus(RequestStatus.APPROVED_BY_GSSSR);
    }

    @PostMapping("/requests/consolidate")
    public Request consolidate(Authentication auth) {
        return consolidation.consolidateAll(me(auth));
    }

    @PostMapping("/requests/{id}/issue")
    public Request issue(Authentication auth, @PathVariable Long id) {
        return allocation.issue(id, me(auth));
    }

    @PostMapping("/stock/transaction")
    public StockTransaction recordTransaction(Authentication auth,
                                              @RequestBody Map<String, Object> body) {
        TxnType type = TxnType.valueOf((String) body.get("type"));
        if (type == TxnType.OUTWARD)
            throw new RuntimeException("IETW cannot post OUTWARD transactions");
        Long itemId = Long.valueOf(body.get("itemId").toString());
        int qty = ((Number) body.get("qty")).intValue();
        return stockService.record(itemId, type, qty, me(auth),
            (String) body.getOrDefault("remarks", ""));
    }
}