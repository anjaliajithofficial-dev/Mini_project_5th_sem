package com.college.stock.controller;

import com.college.stock.dto.NewRequestDto;
import com.college.stock.entity.Request;
import com.college.stock.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {
    private final RequestService requestService;

    public DepartmentController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping("/requests")
    public ResponseEntity<Request> create(@Valid @RequestBody NewRequestDto dto) {
        return ResponseEntity.ok(requestService.create(dto));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<Request>> list() {
        return ResponseEntity.ok(requestService.listForDepartment());
    }
}