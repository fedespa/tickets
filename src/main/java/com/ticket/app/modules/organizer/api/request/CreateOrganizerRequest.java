package com.ticket.app.modules.organizer.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizerRequest(
        @NotBlank(message = "El displayName es obligatorio")
        @Size(max = 100, message = "El displayName no puede superar 100 caracteres")
        String displayName,

        @NotBlank(message = "La bio es obligatoria")
        @Size(max = 500, message = "La bio no puede superar 500 caracteres")
        String bio,

        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
        String phoneContact,

        String instagramUrl,

        String facebookUrl,

        String twitterUrl,

        String linkedinUrl

) {
}
