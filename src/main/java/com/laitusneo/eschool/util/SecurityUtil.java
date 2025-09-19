package com.laitusneo.eschool.util;

import com.laitusneo.eschool.config.JwtAuthFilter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private SecurityUtil() {}

    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? String.valueOf(auth.getPrincipal()) : null;
    }

    public static String getCurrentSchoolId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof JwtAuthFilter.SchoolAdminAuthenticationDetails details) {
            return details.getSchoolId();
        }
        // Fallback: read from JWT via header would require HttpServletRequest; skip for now
        return null;
    }

    public static String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof JwtAuthFilter.SchoolAdminAuthenticationDetails details) {
            return details.getUserId();
        }
        return null;
    }

    public static String getCurrentUserSchoolId() {
        return getCurrentSchoolId();
    }

    public static boolean isCurrentUser(String userId) {
        String currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }
}


