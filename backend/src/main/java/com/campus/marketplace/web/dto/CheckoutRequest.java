package com.campus.marketplace.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckoutRequest(
        @NotBlank String pickupPoint,
        String remark
) {
}
