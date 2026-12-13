package com.college.stock.service;

import com.college.stock.dto.LoginRequest;
import com.college.stock.entity.LoginHistory;
import com.college.stock.entity.User;
import com.college.stock.enums.UserStatus;
import com.college.stock.repository.LoginHistoryRepository;
import com.college.stock.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.college.stock.security.LoginAttemptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final LoginHistoryRepository historyRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService attempts;

    public AuthService(UserRepository userRepository, LoginHistoryRepository historyRepository,
            PasswordEncoder passwordEncoder, LoginAttemptService attempts) {
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.passwordEncoder = passwordEncoder;
        this.attempts = attempts;
    }

    @Transactional
    public User login(LoginRequest request, String ipAddress) {
        LocalDateTime fifteenMinsAgo = LocalDateTime.now().minusMinutes(15);

        long failsByEmail = historyRepository.countFailuresByEmail(request.email(), fifteenMinsAgo);
        long failsByIp = historyRepository.countFailuresByIp(ipAddress, fifteenMinsAgo);

        if (failsByEmail >= 5 || failsByIp >= 20 || attempts.isBlocked(request.email()+"|"+ipAddress)) {
            throw new RuntimeException("Too many failed attempts. Try again in 15 minutes.");
        }

        User user = userRepository.findByEmail(request.email()).orElse(null);
        boolean success = user != null && user.getStatus() == UserStatus.ACTIVE && passwordEncoder.matches(request.password(), user.getPasswordHash());

        recordLogin(user, request.email(), success, ipAddress);

        if (!success) { attempts.failure(request.email()+"|"+ipAddress);
            throw new RuntimeException("Invalid email or password.");
        }
        attempts.success(request.email()+"|"+ipAddress);
        return user;
    }

    @Transactional(readOnly = true)
    public User current(String email) { return userRepository.findByEmail(email).filter(u -> u.getStatus() == UserStatus.ACTIVE).orElseThrow(() -> new RuntimeException("Account is not active")); }

    private void recordLogin(User user, String email, boolean success, String ipAddress) {
        LoginHistory history = new LoginHistory();
        history.setUser(user);
        history.setEmail(email);
        history.setSuccess(success);
        history.setIpAddress(ipAddress);
        historyRepository.save(history);
    }
}
