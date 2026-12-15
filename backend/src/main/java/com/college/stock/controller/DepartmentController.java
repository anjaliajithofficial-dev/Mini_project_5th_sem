package com.college.stock.controller;

import com.college.stock.dto.NewRequestDto;
import com.college.stock.entity.*;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    private final RequestService requestService;
    private final ItemRepository itemRepo;
    private final DepartmentInventoryRepository inventoryRepo;
    private final CurrentUser currentUser;

    public DepartmentController(RequestService requestService,
            ItemRepository itemRepo,
            DepartmentInventoryRepository inventoryRepo,
            CurrentUser currentUser) {
        this.requestService = requestService;
        this.itemRepo = itemRepo;
        this.inventoryRepo = inventoryRepo;
        this.currentUser = currentUser;
    }

    @PostMapping("/requests")
    public ResponseEntity<Request> create(@Valid @RequestBody NewRequestDto dto) {
        return ResponseEntity.ok(requestService.create(dto));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<Request>> list() {
        return ResponseEntity.ok(requestService.listForDepartment());
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> items() {
        return ResponseEntity.ok(itemRepo.findActive());
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<DepartmentInventory>> inventory() {
        Integer deptId = currentUser.get().getDepartment().getId();
        return ResponseEntity.ok(inventoryRepo.findFiltered(deptId));
    }
}