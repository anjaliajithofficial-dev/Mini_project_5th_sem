package com.college.stock.controller;
import com.college.stock.entity.Notification; import com.college.stock.security.CurrentUser; import com.college.stock.service.NotificationService;
import org.springframework.web.bind.annotation.*; import java.util.List; import java.util.Map;
@RestController @RequestMapping("/api/notifications") public class NotificationController {
 private final NotificationService service; private final CurrentUser current;
 public NotificationController(NotificationService service,CurrentUser current){this.service=service;this.current=current;}
 @GetMapping public List<Notification> list(){return service.listForUser(current.get().getId());}
 @GetMapping("/unread-count") public Map<String,Long> unread(){return Map.of("count",service.unreadCount(current.get().getId()));}
 @PostMapping("/read-all") public void readAll(){service.markAllRead(current.get().getId());}
}
