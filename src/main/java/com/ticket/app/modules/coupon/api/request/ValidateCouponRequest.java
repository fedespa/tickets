package com.ticket.app.modules.coupon.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ValidateCouponRequest(

        @NotBlank
        String code,

        @NotNull
        Long ticketTypeId

) {
}
