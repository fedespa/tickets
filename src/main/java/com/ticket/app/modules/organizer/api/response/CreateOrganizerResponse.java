package com.ticket.app.modules.organizer.api.response;

public record CreateOrganizerResponse(
        String displayName,
        String bio,
        String phoneContact,
        String logoUrl,
        String coverImageUrl,
        String instagramUrl,
        String facebookUrl,
        String twitterUrl,
        String linkedinUrl
) {
}
