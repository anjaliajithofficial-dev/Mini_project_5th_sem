// DepartmentController.java
package com.college.stock.web;

import com.college.stock.entity.*;
import com.college.stock.repo.*;
import com.college.stock.service.RequestService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    private final UserRepository users;
    private final RequestService requestService;
    private final DepartmentInventoryRepository inventory;
    private final ItemRepository items;

    public DepartmentController(UserRepository users, RequestService requestService,
                                DepartmentInventoryRepository inventory, ItemRepository items) {
        this.users = users; this.requestService = requestService;
        this.inventory = inventory; this.items = items;
    }

    private User me(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }

    @GetMapping("/items")
    public List<Item> catalog() { return items.findAll(); }

    @GetMapping("/requests")
    public List<Request> myRequests(Authentication auth) {
        User u = me(auth);
        return requestService.byDepartment(u.getDepartment().getId());
    }

    @PostMapping("/requests")
    public Request create(Authentication auth, @RequestBody Map<String, Object> body) {
        User u = me(auth);
        @SuppressWarnings("unchecked")
        Map<String, Integer> raw = (Map<String, Integer>) body.get("items");
        Map<Long, Integer> itemQty = new java.util.HashMap<>();
        raw.forEach((k, v) -> itemQty.put(Long.valueOf(k), v));
        String remarks = (String) body.getOrDefault("remarks", "");
        return requestService.create(u.getDepartment(), u, itemQty, remarks);
    }

    @GetMapping("/my-stock")
    public List<DepartmentInventory> myStock(Authentication auth) {
        User u = me(auth);
        return inventory.findByDepartmentId(u.getDepartment().getId());
    }
}