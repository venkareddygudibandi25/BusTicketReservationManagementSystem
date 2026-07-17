package com.example.demo.audit;

import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuditorAwareImpl implements AuditorAware<Long> {

    @Override
    public Optional<Long> getCurrentAuditor() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // If no authentication or it's the default anonymous user, return a fallback
        if (authentication == null ||
            !authentication.isAuthenticated() ||
            authentication.getPrincipal() instanceof String) {
            // Use 0L (or any default ID) when no real user is authenticated
            return Optional.of(0L);
        }

        // When real authentication is present, cast and return the user ID
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return Optional.ofNullable(userDetails.getId());
    }
}
