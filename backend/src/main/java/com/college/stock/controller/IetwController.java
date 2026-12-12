package com.college.stock.controller;

import com.college.stock.dto.ConsolidateRequest;
import com.college.stock.entity.Request;
import com.college.stock.service.ConsolidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ietw")
public class IetwController {
    private final ConsolidationService consolidationService;

    public IetwController(ConsolidationService consolidationService) {
        this.consolidationService = consolidationService;
    }

    @PostMapping("/consolidate")
    public ResponseEntity<Request> consolidateAll(@RequestBody ConsolidateRequest req) {
        return ResponseEntity.ok(consolidationService.consolidateAll(req.remarks()));
    }
}