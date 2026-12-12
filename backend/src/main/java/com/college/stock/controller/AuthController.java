package com.college.stock.controller;

import com.college.stock.dto.*;
import com.college.stock.entity.User;
import com.college.stock.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController // <--- MUST BE HERE
@RequestMapping("/api/auth") // <--- MUST BE HERE
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login") // <--- MUST BE HERE
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        User user = authService.login(request, http.getRemoteAddr());

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), null, null));

        return ResponseEntity.ok(new LoginResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getDepartment() != null ? user.getDepartment().getId() : null,
                user.getDepartment() != null ? user.getDepartment().getName() : null));
    }
}