package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;

public record UserResponse(
        Long id,
        String loginIdentifier,
        UserRole role,
        String displayName
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getLoginIdentifier(),
                user.getRole(),
                user.getDisplayName()
        );
    }
}
