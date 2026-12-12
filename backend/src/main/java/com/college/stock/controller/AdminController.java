package com.college.stock.controller;

import com.college.stock.dto.DecisionDto;
import com.college.stock.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ApprovalService approvalService;

    public AdminController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping("/requests/{id}/decision")
    public ResponseEntity<Void> decide(@PathVariable Integer id, @Valid @RequestBody DecisionDto dto) {
        approvalService.decide(id, dto);
        return ResponseEntity.ok().build();
    }
}