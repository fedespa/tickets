package com.ticket.app.modules.purchase.service;

import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.ticket.app.infraestructure.mercadopago.MercadoPagoService;
import com.ticket.app.modules.event.model.Event;
import com.ticket.app.modules.event.model.EventStatus;
import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.order.model.OrderItem;
import com.ticket.app.modules.order.model.OrderStatus;
import com.ticket.app.modules.order.repository.OrderRepository;
import com.ticket.app.modules.payment.api.response.PaymentLinkResponse;
import com.ticket.app.modules.payment.exception.PaymentLinkCreationException;
import com.ticket.app.modules.promotion.api.request.PriceResult;
import com.ticket.app.modules.promotion.service.IPricingService;
import com.ticket.app.modules.purchase.api.request.BuyerRequest;
import com.ticket.app.modules.purchase.api.request.CreateOrderRequest;
import com.ticket.app.modules.purchase.api.request.ItemRequest;
import com.ticket.app.modules.purchase.api.response.CreateOrderResponse;
import com.ticket.app.modules.ticketType.exceptions.TicketTypeNotFoundException;
import com.ticket.app.modules.ticketType.exceptions.TicketTypeValidationException;
import com.ticket.app.modules.ticketType.model.TicketType;
import com.ticket.app.modules.ticketType.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final TicketTypeRepository ticketTypeRepository;
    private final IPricingService pricingService;
    private final OrderRepository orderRepository;
    private final MercadoPagoService mpService;

    @Transactional
    public CreateOrderResponse createOrder(CreateOrderRequest request, BuyerRequest buyer) {

        String externalReferenceId = UUID.randomUUID().toString();

        Order order = Order.builder()
                .status(OrderStatus.PENDING)
                .expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .externalReferenceId(externalReferenceId)
                .buyerEmail(buyer.email())
                .buyerName(buyer.fullName())
                .buyerDocumentNumber(buyer.documentNumber())
                .build();

        BigDecimal totalPrice = BigDecimal.ZERO;

        Set<Long> ticketIds = request.items().stream()
                .map(ItemRequest::ticketTypeId)
                .collect(Collectors.toSet());

        List<TicketType> ticketTypes = this.ticketTypeRepository.findAllByIdsForUpdate(ticketIds);

        if (ticketIds.size() != ticketTypes.size()) {
            throw new TicketTypeNotFoundException("Se enviaron tickets que no existen.");
        }

        Map<Long, TicketType> ticketMap = ticketTypes.stream()
                .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        for (ItemRequest item : request.items()){

            TicketType ticketType = ticketMap.get(item.ticketTypeId());
            int quantity = item.quantity();

            validateTicketSale(ticketType, item.quantity());
            PriceResult price = this.pricingService.calculatePrice(
                    ticketType,
                    quantity,
                    request.couponCode()
            );

            ticketType.discountStock(quantity);

            OrderItem orderItem = OrderItem.builder()
                    .ticketType(ticketType)
                    .unitPrice(price.baseUnitPrice())
                    .discountedUnitPrice(price.discountedUnitPrice())
                    .subTotal(price.subTotal())
                    .finalPrice(price.finalPrice())
                    .amount(quantity)
                    .appliedPromotion(price.appliedPromotion())
                    .build();

            order.addItem(orderItem);

            totalPrice = totalPrice.add(price.finalPrice());
        }

        order.setTotal(totalPrice);

        Order savedOrder = this.orderRepository.save(order);

        PaymentLinkResponse paymentResponse;

        try {
            paymentResponse = this.mpService.createPaymentLink(savedOrder);
        } catch (MPException | MPApiException e) {
            throw new PaymentLinkCreationException("No se pudo crear el link de pago");
        }

        savedOrder.setPreferenceId(paymentResponse.preferenceId());

        return new CreateOrderResponse(savedOrder.getId(), paymentResponse.paymentUrl());
    }

    private void validateTicketSale(TicketType ticketType, Integer quantity) {

        Event event = ticketType.getEvent();

        if (event.hasStarted()) {
            throw new TicketTypeValidationException("El evento ya ha comenzado");
        }

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new TicketTypeValidationException(
                    "No se pueden vender tickets: el evento no está publicado"
            );
        }

        if (ticketType.getAvailableStock() < quantity) {
            throw new TicketTypeValidationException(
                    "No hay suficiente stock para " + ticketType.getName() +
                            ". Disponible: " + ticketType.getAvailableStock()
            );
        }

        if (quantity > 6) {
            throw new TicketTypeValidationException(
                    "No se pueden comprar más de 6 tickets por usuario"
            );
        }

    }

}
