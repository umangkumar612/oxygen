package com.eprs.api.security;

import com.eprs.api.users.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static AppUserDetails currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (AppUserDetails) authentication.getPrincipal();
    }

    public static boolean isAdmin() {
        return currentUser().role() == Role.ADMIN;
    }
}
