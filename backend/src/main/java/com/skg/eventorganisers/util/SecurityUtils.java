package com.skg.eventorganisers.util;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

/**
 * Small helper for reading the authenticated principal inside controllers.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static String currentUsername(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("No authenticated user in the current request");
        }
        return authentication.getName();
    }
}
