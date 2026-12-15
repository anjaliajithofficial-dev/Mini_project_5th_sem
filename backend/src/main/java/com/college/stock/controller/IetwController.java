package com.college.stock.controller;

import com.college.stock.dto.ConsolidateRequest;
import com.college.stock.entity.*;
import com.college.stock.repository.*;
import com.college.stock.service.ConsolidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ietw")
public class IetwController {

    private final ConsolidationService consolidationService;
    private final RequestRepository requestRepo;
    private final ItemRepository itemRepo;
    private final CategoryRepository categoryRepo;
    private final StockTransactionRepository txnRepo;

    public IetwController(ConsolidationService consolidationService,
            RequestRepository requestRepo,
            ItemRepository itemRepo,
            CategoryRepository categoryRepo,
            StockTransactionRepository txnRepo) {
        this.consolidationService = consolidationService;
        this.requestRepo = requestRepo;
        this.itemRepo = itemRepo;
        this.categoryRepo = categoryRepo;
        this.txnRepo = txnRepo;
    }

    @PostMapping("/consolidate")
    public ResponseEntity<Request> consolidateAll(@RequestBody ConsolidateRequest req) {
        return ResponseEntity.ok(consolidationService.consolidateAll(req.remarks()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Request>> pending() {
        return ResponseEntity.ok(requestRepo.findPendingDepartmentRequests());
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> items() {
        return ResponseEntity.ok(itemRepo.findActive());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> categories() {
        return ResponseEntity.ok(categoryRepo.findAll());
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<StockTransaction>> transactions() {
        return ResponseEntity.ok(txnRepo.findAll());
    }
}