package com.ticket.app.modules.payment.webhook.service;

import com.ticket.app.infraestructure.mercadopago.MercadoPagoService;
import com.ticket.app.modules.order.service.IOrderService;
import com.ticket.app.modules.payment.exception.PaymentGatewayException;
import com.ticket.app.modules.payment.webhook.api.request.ProcessPaymentNotificationRequestDTO;
import com.ticket.app.modules.payment.webhook.api.response.ProcessPaymentNotificationResponseDTO;
import com.ticket.app.modules.payment.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MercadoPagoWebhookService {

    private final MercadoPagoService mercadoPagoService;
    private final IOrderService orderService;

    @Transactional
    public ProcessPaymentNotificationResponseDTO processPaymentNotification(ProcessPaymentNotificationRequestDTO input) {

        ProcessPaymentNotificationResponseDTO INVALID_NOTIFICATION = validateInput(input);
        if (INVALID_NOTIFICATION != null) return INVALID_NOTIFICATION;

        String paymentId = input.resourceId();

        try {
            Payment paymentDetails = this.mercadoPagoService.getPaymentDetails(paymentId);
            this.orderService.updateOrderStatusFromPayment(paymentDetails);

            return new ProcessPaymentNotificationResponseDTO(true, paymentDetails.getStatus().name());
        } catch (PaymentGatewayException e) {
            return new ProcessPaymentNotificationResponseDTO(false, "GATEWAY_ERROR");
        } catch (Exception e) {
            return new ProcessPaymentNotificationResponseDTO(false, "PROCESSING_ERROR");
        }

    }

    private static ProcessPaymentNotificationResponseDTO validateInput(ProcessPaymentNotificationRequestDTO input) {
        if (input == null || input.resourceId() == null || !"payment".equalsIgnoreCase(input.resourceType())){
            return new ProcessPaymentNotificationResponseDTO(false, "INVALID_NOTIFICATION");
        }

        return null;
    }


}
