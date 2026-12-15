package com.college.stock.controller;

import com.college.stock.entity.Notification;
import com.college.stock.security.CurrentUser;
import com.college.stock.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    private final CurrentUser currentUser;

    public NotificationController(NotificationService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> list() {
        return ResponseEntity.ok(service.listForUser(currentUser.get().getId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> unread() {
        return ResponseEntity.ok(service.unreadCount(currentUser.get().getId()));
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAll() {
        service.markAllRead(currentUser.get().getId());
        return ResponseEntity.ok().build();
    }
}