package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.UserRole;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String loginIdentifier,
        @NotBlank String password,
        String displayName,
        UserRole role
) {
}
