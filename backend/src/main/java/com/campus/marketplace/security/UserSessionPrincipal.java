package com.campus.marketplace.security;

import com.campus.marketplace.domain.UserRole;

public record UserSessionPrincipal(
        Long userId,
        String loginIdentifier,
        String displayName,
        UserRole role
) {
}
