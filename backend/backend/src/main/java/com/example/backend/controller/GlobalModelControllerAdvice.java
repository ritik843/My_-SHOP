package com.example.backend.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.backend.config.SessionKeys;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalModelControllerAdvice {

    @ModelAttribute("loggedInUsername")
    public String loggedInUsername(HttpSession session) {
        Object value = session.getAttribute(SessionKeys.USERNAME);
        return value == null ? null : value.toString();
    }

    @ModelAttribute("loggedInRole")
    public String loggedInRole(HttpSession session) {
        Object value = session.getAttribute(SessionKeys.ROLE);
        return value == null ? null : value.toString();
    }
}
