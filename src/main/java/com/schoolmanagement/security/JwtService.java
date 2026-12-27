package com.schoolmanagement.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Skeleton JWT service.
 * <p>
 * Ticket #5 implements token generation, validation, and expiration.
 * This placeholder holds the configuration properties so the
 * application context starts cleanly.
 */
@Service
public class JwtService {

    @Value("${app.jwt.secret:dev-secret-key-change-in-production}")
    private String secret;

    @Value("${app.jwt.expiration:86400000}")
    private long expiration;

    // Ticket #5: generateToken(UserDetails), extractUsername(String token),
    // validateToken(String token, UserDetails), extractExpiration(String token)
}
