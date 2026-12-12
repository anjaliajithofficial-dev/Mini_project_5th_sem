package com.college.stock.service;

import com.college.stock.dto.LoginRequest;
import com.college.stock.entity.LoginHistory;
import com.college.stock.entity.User;
import com.college.stock.enums.UserStatus;
import com.college.stock.repository.LoginHistoryRepository;
import com.college.stock.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final LoginHistoryRepository historyRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, LoginHistoryRepository historyRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User login(LoginRequest request, String ipAddress) {
        LocalDateTime fifteenMinsAgo = LocalDateTime.now().minusMinutes(15);

        long failsByEmail = historyRepository.countFailuresByEmail(request.email(), fifteenMinsAgo);
        long failsByIp = historyRepository.countFailuresByIp(ipAddress, fifteenMinsAgo);

        if (failsByEmail >= 5 || failsByIp >= 20) {
            throw new RuntimeException("Too many failed attempts. Try again in 15 minutes.");
        }

        User user = userRepository.findByEmail(request.email()).orElse(null);
        boolean success = user != null && passwordEncoder.matches(request.password(), user.getPasswordHash());

        recordLogin(user, request.email(), success, ipAddress);

        if (!success)
            throw new RuntimeException("Invalid email or password.");
        if (user.getStatus() != UserStatus.ACTIVE)
            throw new RuntimeException("Account is inactive.");

        return user;
    }

    private void recordLogin(User user, String email, boolean success, String ipAddress) {
        LoginHistory history = new LoginHistory();
        history.setUser(user);
        history.setEmail(email);
        history.setSuccess(success);
        history.setIpAddress(ipAddress);
        historyRepository.save(history);
    }
}