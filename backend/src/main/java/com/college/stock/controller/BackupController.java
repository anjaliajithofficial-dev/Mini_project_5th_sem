package com.college.stock.controller;

import com.college.stock.service.BackupService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@RestController
@RequestMapping("/api/admin/backup")
public class BackupController {
    private final BackupService service;

    public BackupController(BackupService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> create() throws Exception {
        String name = service.createBackup();
        return ResponseEntity.ok(Map.of("file", name));
    }

    @GetMapping("/list")
    public ResponseEntity<List<Map<String, String>>> list() {
        return ResponseEntity.ok(service.list());
    }

    @GetMapping("/download/{name}")
    public ResponseEntity<FileSystemResource> download(@PathVariable String name) {
        Path p = service.resolve(name);
        if (!Files.exists(p))
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name)
                .body(new FileSystemResource(p));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        service.delete(name);
        return ResponseEntity.ok().build();
    }
}