package com.ticket.app.modules.purchase.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record BuyerRequest(

        @Email
        @NotBlank
        String email,

        @NotBlank
        String fullName,

        @NotBlank
        String documentNumber

) {
}
