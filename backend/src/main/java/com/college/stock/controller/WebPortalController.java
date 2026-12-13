package com.college.stock.controller;

import com.college.stock.dto.LoginRequest;
import com.college.stock.entity.User;
import com.college.stock.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class WebPortalController {
    private final AuthService authService;
    public WebPortalController(AuthService authService) { this.authService = authService; }

    @GetMapping({"/", "/login"})
    public String login(Model model) { model.addAttribute("error", null); return "login"; }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String email, @RequestParam String password,
                              HttpServletRequest request, Model model) {
        try {
            User user = authService.login(new LoginRequest(email, password), request.getRemoteAddr());
            var authorities = List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities));
            SecurityContextHolder.setContext(context);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
            return "redirect:/portal";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "login";
        }
    }

    @GetMapping("/portal")
    public String portal(Model model, org.springframework.security.core.Authentication authentication) {
        User user = authService.current(authentication.getName());
        model.addAttribute("user", user);
        return "portal";
    }

    @GetMapping("/toc-visualizer")
    public String tocVisualizer() {
        return "toc-visualizer";
    }
}
