package com.college.stock.service;

import com.college.stock.entity.ActivityLog;
import com.college.stock.entity.User;
import com.college.stock.repository.ActivityLogRepository;
import com.college.stock.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {

    private final ActivityLogRepository repo;
    private final CurrentUser currentUser;

    public AuditService(ActivityLogRepository repo, CurrentUser currentUser) {
        this.repo = repo;
        this.currentUser = currentUser;
    }

    public void log(String action) {
        User user = currentUser.getOrNull();
        if (user == null)
            return;

        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);

        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                String xff = req.getHeader("X-Forwarded-For");
                log.setIpAddress(xff != null ? xff.split(",")[0].trim() : req.getRemoteAddr());
            }
        } catch (Exception e) {
            log.setIpAddress("UNKNOWN");
        }

        repo.save(log);
    }
}