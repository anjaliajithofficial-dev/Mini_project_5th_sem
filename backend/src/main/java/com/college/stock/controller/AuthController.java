// AuthController.java
package com.college.stock.web;

import com.college.stock.entity.User;
import com.college.stock.repo.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    public AuthController(UserRepository users) { this.users = users; }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        if (auth == null) throw new RuntimeException("Not logged in");
        User u = users.findByEmail(auth.getName()).orElseThrow();
        return Map.of(
            "id", u.getId(),
            "email", u.getEmail(),
            "fullName", u.getFullName(),
            "role", u.getRole().name(),
            "department", u.getDepartment() == null ? "" : u.getDepartment().getName()
        );
    }
}