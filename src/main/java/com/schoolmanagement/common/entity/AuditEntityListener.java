package com.schoolmanagement.common.entity;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import java.time.Instant;

/**
 * JPA entity listener that populates the audit columns of {@link AuditableEntity}.
 * <p>
 * The current user is taken from the Spring Security context and falls back to
 * {@value #SYSTEM_USER} when no authenticated user is present.
 */
public class AuditEntityListener {

    public static final String SYSTEM_USER = "system";

    @PrePersist
    public void beforeCreate(AuditableEntity entity) {
        Instant now = Instant.now();
        String user = currentUser();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedBy(user);
        entity.setUpdatedBy(user);
    }

    @PreUpdate
    public void beforeUpdate(AuditableEntity entity) {
        entity.setUpdatedAt(Instant.now());
        entity.setUpdatedBy(currentUser());
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || !StringUtils.hasText(authentication.getName())) {
            return SYSTEM_USER;
        }
        return authentication.getName();
    }
}
