package com.ticket.app.modules.payment.webhook.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MercadoPagoNotificationDTO(

        String action,

        @JsonProperty("api_version")
        String apiVersion,

        NotificationData data,

        @JsonProperty("date_created")
        String dateCreated,

        long id,

        @JsonProperty("live_mode")
        boolean liveMode,

        String type,

        @JsonProperty("user_id")
        long userId

) {

    public record NotificationData(
            String id // ID of the resource (e.g., payment ID)
    ) {}

}
