package com._s26582.smart.rental.contract.management.system.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Who is logged in right now?
 *
 * Spring Security keeps the logged-in user in the SESSION. For every request it puts
 * that user in the SecurityContext, and here we read the username from it.
 *
 * The services use this to show each landlord ONLY their own data.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    /** The username of the logged-in landlord, or null for a visitor who is not logged in. */
    public static String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) return null;
        return auth.getName();
    }
}
