package com.schoolmanagement.security;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Skeleton authentication controller.
 * <p>
 * Ticket #5 implements the real /login, /register, and /logout endpoints
 * with JWT issuance. These placeholders return appropriate responses so
 * the routes exist and are documented in Swagger.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Placeholder login endpoint. Ticket #5 validates credentials and
     * issues a JWT access token.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(HttpServletRequest request) {
        return ResponseEntity.ok().body("Login endpoint — implemented in ticket #5");
    }

    /**
     * Placeholder registration endpoint. Ticket #5 creates a User and
     * linked domain record (Student/Teacher/ParentGuardian).
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(HttpServletRequest request) {
        return ResponseEntity.ok().body("Register endpoint — implemented in ticket #5");
    }

    /**
     * Placeholder logout endpoint. Stateless JWT — client discards token.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        return ResponseEntity.ok().body("Logout endpoint — implemented in ticket #5");
    }
}
