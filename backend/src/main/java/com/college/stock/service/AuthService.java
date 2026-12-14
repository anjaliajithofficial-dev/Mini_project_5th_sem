// src/main/java/com/college/stock/service/AuthService.java
package com.college.stock.service;

import com.college.stock.entity.LoginHistory;
import com.college.stock.entity.User;
import com.college.stock.entity.enums.UserStatus;
import com.college.stock.repo.LoginHistoryRepository;
import com.college.stock.repo.UserRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AuthService implements AuthenticationProvider {

    private static final int MAX_FAILED = 5;
    private static final Duration BLOCK_WINDOW = Duration.ofMinutes(15);

    private final UserRepository users;
    private final LoginHistoryRepository history;
    private final PasswordEncoder encoder;
    private final TocEventPublisher toc;

    public AuthService(UserRepository users,
                       LoginHistoryRepository history,
                       PasswordEncoder encoder,
                       TocEventPublisher toc) {
        this.users = users;
        this.history = history;
        this.encoder = encoder;
        this.toc = toc;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    @Override
    @Transactional
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = String.valueOf(authentication.getName()).trim().toLowerCase();
        String rawPassword = String.valueOf(authentication.getCredentials());
        String ip = currentIp();

        User user = users.findByEmail(email).orElse(null);

        // --- not found
        if (user == null) {
            record(email, ip, false, "User not found");
            toc.publish("LOGIN_FAILED", "User", email, Map.of("ip", ip, "reason", "not_found"));
            throw new BadCredentialsException("Invalid email or password");
        }

        // --- account not active
        if (user.getStatus() != UserStatus.ACTIVE) {
            record(email, ip, false, "Account " + user.getStatus());
            toc.publish("LOGIN_FAILED", "User", email, Map.of("ip", ip, "reason", "status"));
            throw new LockedException("Account is " + user.getStatus());
        }

        // --- still blocked?
        Instant now = Instant.now();
        if (user.getBlockedUntil() != null && user.getBlockedUntil().isAfter(now)) {
            record(email, ip, false, "Blocked until " + user.getBlockedUntil());
            toc.publish("LOGIN_FAILED", "User", email, Map.of("ip", ip, "reason", "blocked"));
            throw new LockedException("Account temporarily blocked. Try again later.");
        }

        // --- password check
        if (!encoder.matches(rawPassword, user.getPassword())) {
            int attempts = (user.getFailedAttempts() == null ? 0 : user.getFailedAttempts()) + 1;
            user.setFailedAttempts(attempts);
            if (attempts >= MAX_FAILED) {
                user.setBlockedUntil(now.plus(BLOCK_WINDOW));
            }
            users.save(user);

            record(email, ip, false, "Wrong password (attempt " + attempts + ")");
            toc.publish("LOGIN_FAILED", "User", email,
                    Map.of("ip", ip, "reason", "password", "attempts", attempts));
            throw new BadCredentialsException("Invalid email or password");
        }

        // --- success: reset counters
        user.setFailedAttempts(0);
        user.setBlockedUntil(null);
        users.save(user);

        record(email, ip, true, "Login OK");
        toc.publish("LOGIN_SUCCESS", "User", email,
                Map.of("role", user.getRole().name(),
                       "department", user.getDepartment() == null ? "" : user.getDepartment().getName()));

        return new UsernamePasswordAuthenticationToken(
                user.getEmail(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }

    private void record(String email, String ip, boolean success, String message) {
        try {
            history.save(LoginHistory.builder()
                    .email(email).ip(ip).success(success).message(message).build());
        } catch (Exception ignored) { /* history must never break login */ }
    }

    private String currentIp() {
        try {
            return org.springframework.web.context.request.RequestContextHolder
                    .currentRequestAttributes() instanceof org.springframework.web.context.request.ServletRequestAttributes attrs
                    ? attrs.getRequest().getRemoteAddr()
                    : "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }
}