package com.campus.marketplace.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthenticatedUser {

    private AuthenticatedUser() {
    }

    public static void requireOwner(Long pathUserId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserSessionPrincipal principal)) {
            throw new PathUserMismatchException();
        }
        if (pathUserId == null || !pathUserId.equals(principal.userId())) {
            throw new PathUserMismatchException();
        }
    }
}
