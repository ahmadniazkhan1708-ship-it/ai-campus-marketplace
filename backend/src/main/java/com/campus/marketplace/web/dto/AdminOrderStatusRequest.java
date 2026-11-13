package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record AdminOrderStatusRequest(@NotNull OrderStatus status) {
}
