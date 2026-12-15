package com.college.stock.controller;

import com.college.stock.dto.LoginRequest;
import com.college.stock.dto.LoginResponse;
import com.college.stock.entity.User;
import com.college.stock.repository.UserRepository;
import com.college.stock.security.CurrentUser;
import com.college.stock.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final CurrentUser currentUser;
    private final UserRepository userRepo;

    public AuthController(AuthService authService,
            AuthenticationManager authenticationManager,
            CurrentUser currentUser,
            UserRepository userRepo) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.currentUser = currentUser;
        this.userRepo = userRepo;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req,
            HttpServletRequest request,
            HttpServletResponse response) {
        // 1. Let Spring Security validate the password and load roles
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));

        // 2. Store the authenticated context in the HTTP session
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);

        // 3. Return the user data for the React app
        User user = userRepo.findByEmail(req.email()).orElseThrow();
        return ResponseEntity.ok(new LoginResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getDepartment() != null ? user.getDepartment().getId() : null,
                user.getDepartment() != null ? user.getDepartment().getName() : null));
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me() {
        User user = currentUser.getOrNull();
        if (user == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(new LoginResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getDepartment() != null ? user.getDepartment().getId() : null,
                user.getDepartment() != null ? user.getDepartment().getName() : null));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return ResponseEntity.ok().build();
    }
}