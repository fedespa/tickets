package com.ticket.app.modules.order.api.dto;

import com.ticket.app.modules.order.model.OrderItem;
import com.ticket.app.modules.order.model.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(

        @NotNull
        Long id,

        @NotEmpty
        List<OrderItem> orderItems,

        @NotNull
        OrderStatus status,

        @NotNull
        Instant expiresAt,

        @NotBlank
        String buyerEmail,

        @NotBlank
        String buyerName,

        @NotNull
        BigDecimal total

) {
}
