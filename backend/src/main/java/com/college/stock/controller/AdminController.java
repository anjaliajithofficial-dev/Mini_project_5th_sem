// AdminController.java
package com.college.stock.web;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.RequestStatus;
import com.college.stock.entity.enums.TxnType;
import com.college.stock.repo.*;
import com.college.stock.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository users;
    private final ItemService itemService;
    private final CategoryService categoryService;
    private final RequestService requestService;
    private final ApprovalService approvalService;
    private final StockService stockService;

    public AdminController(UserRepository users, ItemService itemService,
                           CategoryService categoryService, RequestService requestService,
                           ApprovalService approvalService, StockService stockService) {
        this.users = users; this.itemService = itemService;
        this.categoryService = categoryService; this.requestService = requestService;
        this.approvalService = approvalService; this.stockService = stockService;
    }

    private User me(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }

    // --- Categories
    @GetMapping("/categories")
    public List<Category> categories() { return categoryService.all(); }

    @PostMapping("/categories")
    public Category createCategory(@RequestBody Map<String, String> body) {
        return categoryService.create(body.get("name"), body.get("description"));
    }

    // --- Items
    @GetMapping("/items")
    public List<Item> items() { return itemService.activeItems(); }

    @PostMapping("/items")
    public Item createItem(@RequestBody Map<String, Object> body) {
        return itemService.create(
            (String) body.get("name"),
            Long.valueOf(body.get("categoryId").toString()),
            ((Number) body.get("quantity")).intValue(),
            ((Number) body.getOrDefault("minimumStock", 0)).intValue(),
            new BigDecimal(body.getOrDefault("price", "0").toString()),
            (String) body.getOrDefault("unit", ""),
            (String) body.getOrDefault("location", "")
        );
    }

    @DeleteMapping("/items/{id}")
    public Map<String, String> archiveItem(@PathVariable Long id) {
        itemService.archive(id);
        return Map.of("status", "archived");
    }

    // --- Approval desk
    @GetMapping("/requests/awaiting")
    public List<Request> awaiting() {
        return requestService.byStatus(RequestStatus.CONSOLIDATED_BY_IETW);
    }

    @PostMapping("/requests/{id}/decision")
    public Request decide(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ApprovalService.Decision decision =
            ApprovalService.Decision.valueOf((String) body.get("decision"));

        Map<Long, Integer> approvedQty = new java.util.HashMap<>();
        Object raw = body.get("approvedQtyByItem");
        if (raw instanceof Map<?, ?> m) {
            m.forEach((k, v) ->
                approvedQty.put(Long.valueOf(k.toString()), ((Number) v).intValue()));
        }
        return approvalService.decide(id, decision, approvedQty,
            (String) body.getOrDefault("remarks", ""));
    }

    // --- Transactions
    @PostMapping("/stock/transaction")
    public StockTransaction recordTransaction(Authentication auth,
                                              @RequestBody Map<String, Object> body) {
        TxnType type = TxnType.valueOf((String) body.get("type"));
        Long itemId = Long.valueOf(body.get("itemId").toString());
        int qty = ((Number) body.get("qty")).intValue();
        return stockService.record(itemId, type, qty, me(auth),
            (String) body.getOrDefault("remarks", ""));
    }
}