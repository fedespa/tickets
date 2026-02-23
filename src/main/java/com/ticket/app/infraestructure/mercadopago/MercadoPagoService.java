package com.ticket.app.infraestructure.mercadopago;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.*;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;
import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.order.repository.OrderRepository;
import com.ticket.app.modules.payment.api.response.PaymentLinkResponse;
import com.ticket.app.modules.payment.exception.PaymentGatewayException;
import com.ticket.app.modules.payment.model.Payment;
import com.ticket.app.modules.payment.model.PaymentMethod;
import com.ticket.app.modules.payment.model.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MercadoPagoService {

    private final OrderRepository orderRepository;

    @Value("${external.api.url}")
    private String apiUrl;

    public Payment getPaymentDetails(String paymentId) throws PaymentGatewayException {
        try {
            PaymentClient client = new PaymentClient();
            com.mercadopago.resources.payment.Payment mpPayment = client.get(Long.parseLong(paymentId));

            if (mpPayment == null) {
                throw new PaymentGatewayException("Payment not found with ID: " + paymentId);
            }

            PaymentStatus status = mapMercadoPagoStatus(PaymentStatus.valueOf(mpPayment.getStatus().toUpperCase()));
            PaymentMethod method = mapMercadoPagoMethod(mpPayment.getPaymentMethodId());

            Order order = this.orderRepository.findByExternalReferenceId(mpPayment.getExternalReference())
                    .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

            return Payment.builder()
                    .externalPaymentId(mpPayment.getId().toString())
                    .paidAt(mpPayment.getDateApproved() != null ? mpPayment.getDateApproved().toInstant() : null)
                    .order(order)
                    .status(status)
                    .statusDetail(mpPayment.getStatusDetail())
                    .paymentMethod(method)
                    .amount(mpPayment.getTransactionAmount())
                    .currency("ARS")
                    .build();
        } catch (NumberFormatException e) {
            throw new PaymentGatewayException("Invalid payment ID format.", e);
        } catch (MPApiException e) {
            if (e.getStatusCode() == 404) {
                throw new PaymentGatewayException("Payment not found with ID: " + paymentId, e);
            }
            throw new PaymentGatewayException("Mercado Pago API error: " + e.getApiResponse().getContent(), e);
        } catch (MPException e) {
            throw new PaymentGatewayException("Mercado Pago SDK error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new PaymentGatewayException("Unexpected error getting payment details.", e);
        }
    }

    public PaymentLinkResponse createPaymentLink(Order order) throws MPException, MPApiException {

        PreferenceItemRequest item = PreferenceItemRequest.builder()
                .title("Entradas - Orden #" + order.getId())
                .quantity(1)
                .description("Compra de entradas para evento XYZ")
                .unitPrice(order.getTotal())
                .currencyId("ARS")
                .build();

        Map<String, Object> metadata = Map.of(
                "order_id", order.getId()
        );

        PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                .success(this.apiUrl + "/api/success")
                .pending(this.apiUrl + "/api/pending")
                .failure(this.apiUrl + "/api/failure")
                .build();

        PreferencePayerRequest payer = PreferencePayerRequest.builder()
                .email(order.getBuyerEmail())
                .name(order.getBuyerName())
                .build();

        PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                .items(List.of(item))
                .payer(payer)
                .backUrls(backUrls)
                .externalReference(order.getExternalReferenceId())
                .metadata(metadata)
                .notificationUrl(this.apiUrl + "/api/webhook/mercadopago")
                .autoReturn("approved")
                .build();

        PreferenceClient preferenceClient = new PreferenceClient();

        Preference preference = preferenceClient.create(preferenceRequest);

        return new PaymentLinkResponse(
                preference.getId(),
                preference.getSandboxInitPoint()
        );

    }

    private PaymentStatus mapMercadoPagoStatus(PaymentStatus status) {
        if (status == null) return PaymentStatus.UNKNOWN;

        return switch (status) {
            case APPROVED -> PaymentStatus.APPROVED;
            case PENDING -> PaymentStatus.PENDING;
            case AUTHORIZED -> PaymentStatus.AUTHORIZED;
            case IN_PROCESS -> PaymentStatus.IN_PROCESS;
            case IN_MEDIATION -> PaymentStatus.IN_MEDIATION;
            case REJECTED -> PaymentStatus.REJECTED;
            case CANCELLED -> PaymentStatus.CANCELLED;
            case REFUNDED -> PaymentStatus.REFUNDED;
            case CHARGED_BACK -> PaymentStatus.CHARGED_BACK;
            default -> PaymentStatus.UNKNOWN;
        };
    }

    private PaymentMethod mapMercadoPagoMethod(String methodId) {
        if (methodId == null) return PaymentMethod.UNKNOWN;
        // Basic mapping, can be expanded based on actual method IDs used
        if (methodId.startsWith("pix")) {
            return PaymentMethod.PIX;
        } else if (methodId.matches("visa|master|amex|elo|hipercard|diners|discover|aura|jcb")) {
            return PaymentMethod.CREDIT_CARD;
        }
        // Add mappings for other payment methods if needed
        return PaymentMethod.OTHER; // Or Payment.PaymentMethod.OTHER
    }


}
