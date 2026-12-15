package com.college.stock.controller;

import com.college.stock.service.ReportService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/stock.csv")
    public ResponseEntity<byte[]> stockCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=stock.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(service.stockCsv());
    }

    @GetMapping("/requests.csv")
    public ResponseEntity<byte[]> requestsCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=requests.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(service.requestsCsv());
    }
}