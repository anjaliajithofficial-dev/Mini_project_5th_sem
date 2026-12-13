package com.college.stock.service;

import com.college.stock.entity.Notification;
import com.college.stock.entity.Request;
import com.college.stock.entity.User;
import com.college.stock.enums.Role;
import com.college.stock.enums.UserStatus;
import com.college.stock.enums.RequestStatus;
import com.college.stock.repository.NotificationRepository;
import com.college.stock.repository.RequestRepository;
import com.college.stock.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificationService {

    private final NotificationRepository notifRepo;
    private final RequestRepository requestRepo;
    private final UserRepository userRepo;

    public NotificationService(NotificationRepository notifRepo, RequestRepository requestRepo,
            UserRepository userRepo) {
        this.notifRepo = notifRepo;
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
    }

    public void create(Integer userId, String title, String message) { // Changed Long to Integer
        Notification n = new Notification();
        n.setUser(userRepo.getReferenceById(userId));
        n.setTitle(title);
        n.setMessage(message);
        notifRepo.save(n);
    }

    public void notifyStakeholders(Integer requestId, String message, String title) { // Changed Long to Integer
        Request r = requestRepo.findById(requestId).orElse(null);
        if (r == null)
            return;

        Set<Integer> ids = new LinkedHashSet<>(); // Changed Set<Long> to Set<Integer>
        ids.add(r.getRequestedBy().getId());
        userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.IETW && u.getStatus() == UserStatus.ACTIVE)
                .forEach(u -> ids.add(u.getId()));
        userRepo.findAll().stream().filter(u -> u.getRole() == Role.GSSSR && u.getStatus() == UserStatus.ACTIVE)
                .forEach(u -> ids.add(u.getId()));
        if(r.getStatus()==RequestStatus.ISSUED||r.getStatus()==RequestStatus.PARTIALLY_ISSUED)
            userRepo.findAll().stream().filter(u->u.getDepartment()!=null&&u.getDepartment().getId().equals(r.getDepartment().getId())).forEach(u->ids.add(u.getId()));

        ids.forEach(id -> create(id, title, message));
    }

    public long unreadCount(Integer userId) { // Changed Long to Integer
        return notifRepo.countByUserIdAndIsReadFalse(userId);
    }

    public List<Notification> listForUser(Integer userId) { // Changed Long to Integer
        return notifRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public void markAllRead(Integer userId) { // Changed Long to Integer
        notifRepo.markAllRead(userId);
    }
}
