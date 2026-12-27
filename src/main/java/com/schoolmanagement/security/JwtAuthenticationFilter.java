package com.schoolmanagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Skeleton JWT authentication filter.
 * <p>
 * Ticket #5 implements the real JWT extraction, validation, and
 * SecurityContext population. This placeholder is a no-op so the
 * application starts with the filter correctly positioned in the chain.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // No-op placeholder: ticket #5 populates SecurityContext from the JWT
        filterChain.doFilter(request, response);
    }

    /**
     * Placeholder for ticket #5: extract and validate the JWT from the
     * Authorization header, then set the Authentication in the
     * SecurityContextHolder.
     */
    private Authentication resolveAuthentication(HttpServletRequest request) {
        return null;
    }
}
