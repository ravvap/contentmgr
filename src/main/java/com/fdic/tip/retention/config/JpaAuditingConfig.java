package com.fdic.tip.retention.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

/**
 * Enables Spring Data JPA auditing (populates created_by, updated_by, etc.)
 * and scheduling (for allowlist refresh).
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableScheduling
public class JpaAuditingConfig {

    /**
     * Resolves the current principal name from the JWT 'oid' claim.
     * Falls back to 'system' for non-authenticated contexts (e.g. Flyway seeds).
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return Optional.of("system");
            }
            Object principal = auth.getPrincipal();
            if (principal instanceof Jwt jwt) {
                // Use the OID (service principal object ID) as the auditor
                String oid = jwt.getClaimAsString("oid");
                return Optional.ofNullable(oid != null ? oid : jwt.getSubject());
            }
            return Optional.of(auth.getName());
        };
    }
}
