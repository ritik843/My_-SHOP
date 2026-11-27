package com.example.backend.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.backend.model.Role;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        Object roleAttr = request.getSession().getAttribute(SessionKeys.ROLE);
        String uri = request.getRequestURI();

        if (roleAttr == null) {
            response.sendRedirect("/login");
            return false;
        }

        Role role = Role.valueOf(roleAttr.toString());
        if (uri.startsWith("/admin") && role != Role.ADMIN) {
            response.sendRedirect("/employee/billing");
            return false;
        }
        if (uri.startsWith("/employee") && role != Role.EMPLOYEE) {
            response.sendRedirect("/admin/dashboard");
            return false;
        }
        return true;
    }
}
