package com.edugrade.controller;

import com.edugrade.model.User;
import com.edugrade.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController — handles login and registration.
 *
 * Endpoints:
 *   POST /api/auth/login     → returns JWT token
 *   POST /api/auth/register  → creates account, returns JWT token
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // ── POST /api/auth/login ─────────────────────────

    /**
     * Authenticate an existing user and return a JWT.
     *
     * Request body:
     * {
     *   "email":    "alice@school.edu",
     *   "password": "student123"
     * }
     *
     * Response:
     * {
     *   "token": "eyJhbGci...",
     *   "type":  "Bearer",
     *   "id":    2,
     *   "name":  "Alice Johnson",
     *   "email": "alice@school.edu",
     *   "role":  "STUDENT"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            Map<String, Object> response = authService.login(req.email, req.password);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(Map.of("success", false, "message", "Invalid email or password"));
        }
    }

    // ── POST /api/auth/register ───────────────────────

    /**
     * Register a new user account.
     *
     * Request body:
     * {
     *   "name":      "Bob Smith",
     *   "email":     "bob@school.edu",
     *   "password":  "securePass1",
     *   "role":      "STUDENT",
     *   "className": "10-B"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            User.Role role = (req.role != null)
                    ? User.Role.valueOf(req.role.toUpperCase())
                    : User.Role.STUDENT;

            Map<String, Object> response = authService.register(
                    req.name, req.email, req.password, role, req.className);

            return ResponseEntity.status(201).body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ── Request DTOs (inner classes) ─────────────────

    @Data
    static class LoginRequest {
        @NotBlank @Email
        private String email;

        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    static class RegisterRequest {
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        private String role;       // "STUDENT" or "ADMIN"
        private String className;  // e.g. "10-A" — only for students
    }
}
