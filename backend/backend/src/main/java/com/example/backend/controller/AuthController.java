package com.example.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.backend.config.SessionKeys;
import com.example.backend.model.Role;
import com.example.backend.model.User;
import com.example.backend.service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        Object role = session.getAttribute(SessionKeys.ROLE);
        if (role == null) {
            return "redirect:/login";
        }
        if (Role.ADMIN.name().equals(role.toString())) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/employee/billing";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        User user = authService.authenticate(username, password).orElse(null);
        if (user == null) {
            model.addAttribute("error", "Invalid username or password.");
            return "login";
        }
        session.setAttribute(SessionKeys.USER_ID, user.getId());
        session.setAttribute(SessionKeys.USERNAME, user.getUsername());
        session.setAttribute(SessionKeys.ROLE, user.getRole().name());

        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/employee/billing";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
