package com.hospital.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// This class checks the login before opening any admin or user page.
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String path = request.getRequestURI();
        HttpSession session = request.getSession();

        if (path.startsWith("/admin") && session.getAttribute("loggedAdmin") == null) {
            response.sendRedirect("/admin/login");
            return false;
        }

        if (path.startsWith("/user") && session.getAttribute("loggedPatient") == null) {
            response.sendRedirect("/login");
            return false;
        }

        return true;
    }
}
