package com.ticket.app.modules.payment.webhook.api.controller;

import com.ticket.app.modules.payment.webhook.api.request.MercadoPagoNotificationDTO;
import com.ticket.app.modules.payment.webhook.api.request.ProcessPaymentNotificationRequestDTO;
import com.ticket.app.modules.payment.webhook.service.MercadoPagoWebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhook/mercadopago")
@RequiredArgsConstructor
public class MercadoPagoWebhookController {

    private final MercadoPagoWebhookService webhookService;

    @PostMapping
    public ResponseEntity<Void> handleWebhook(@RequestBody(required = false) MercadoPagoNotificationDTO inputData){

        System.out.println("MercadoPagoWebhookController handleWebhook" + inputData);

        if (inputData == null || inputData.data() == null || inputData.data().id() == null || inputData.type() == null) {
            System.out.println("Received invalid Mercado Pago notification" + inputData);
            return ResponseEntity.ok().build(); // Always acknowledge
        }

        String resourceId = inputData.data().id(); // payment id
        String resourceType = inputData.type(); // e.g., "payment"

        if (!"payment".equalsIgnoreCase(resourceType)) {
            System.out.println("Ignoring non-payment notification type: {}" + resourceType);
            return ResponseEntity.ok().build(); // Acknowledge but skip processing
        }

        try {
            var request = new ProcessPaymentNotificationRequestDTO(resourceId, resourceType);
            var result = this.webhookService.processPaymentNotification(request);

            if (result.success()) {
                System.out.println("Payment" + resourceId + " processed successfully. Status:" + result.updatedStatus());
            } else {
                System.out.println("Payment" + resourceId + " processing returned failure. Status: " + result.updatedStatus());
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            System.out.println("Error processing payment notification");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
