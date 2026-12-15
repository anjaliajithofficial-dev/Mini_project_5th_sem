package com.college.stock.controller;

import com.college.stock.dto.DecisionDto;
import com.college.stock.entity.*;
import com.college.stock.enums.RequestStatus;
import com.college.stock.repository.*;
import com.college.stock.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ApprovalService approvalService;
    private final ItemRepository itemRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;
    private final ActivityLogRepository logRepo;
    private final RequestRepository requestRepo;

    public AdminController(ApprovalService approvalService,
            ItemRepository itemRepo,
            CategoryRepository categoryRepo,
            UserRepository userRepo,
            ActivityLogRepository logRepo,
            RequestRepository requestRepo) {
        this.approvalService = approvalService;
        this.itemRepo = itemRepo;
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
        this.logRepo = logRepo;
        this.requestRepo = requestRepo;
    }

    // Approval Desk — list consolidated requests waiting for GSSSR
    @GetMapping("/approvals")
    public ResponseEntity<List<Request>> approvals() {
        return ResponseEntity.ok(
                requestRepo.findConsolidatedByStatuses(
                        List.of(RequestStatus.CONSOLIDATED_BY_IETW)));
    }

    // Approve / Partial / Reject
    @PostMapping("/requests/{id}/decision")
    public ResponseEntity<Void> decide(@PathVariable Integer id,
            @Valid @RequestBody DecisionDto dto) {
        approvalService.decide(id, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> items() {
        return ResponseEntity.ok(itemRepo.findAll());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> categories() {
        return ResponseEntity.ok(categoryRepo.findAll());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> users() {
        return ResponseEntity.ok(userRepo.findAll());
    }

    @GetMapping("/logs")
    public ResponseEntity<List<ActivityLog>> logs() {
        return ResponseEntity.ok(logRepo.findAll());
    }
}