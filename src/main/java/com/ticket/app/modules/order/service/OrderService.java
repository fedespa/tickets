package com.ticket.app.modules.order.service;

import com.ticket.app.modules.order.exception.OrderNotFoundException;
import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.order.model.OrderStatus;
import com.ticket.app.modules.order.repository.OrderRepository;
import com.ticket.app.modules.payment.model.Payment;
import com.ticket.app.modules.payment.model.PaymentStatus;
import com.ticket.app.modules.payment.repository.PaymentRepository;
import com.ticket.app.modules.ticket.api.dto.TicketData;
import com.ticket.app.modules.ticket.event.PurchaseCompletedEvent;
import com.ticket.app.modules.ticket.event.TicketEventPublisher;
import com.ticket.app.modules.ticket.model.Ticket;
import com.ticket.app.modules.ticket.service.ITicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ITicketService ticketService;
    private final TicketEventPublisher ticketEventPublisher;

    @Override
    @Transactional
    public void updateOrderStatusFromPayment(Payment payment) {

        Order order = payment.getOrder();

        if (order == null) {
            throw new OrderNotFoundException();
        }

        if (order.getStatus() == OrderStatus.PAID && payment.getStatus() == PaymentStatus.APPROVED) {
            return;
        }

        Payment existingPayment = this.paymentRepository.findByExternalPaymentId(payment.getExternalPaymentId())
                .orElse(null);

        if (existingPayment == null) {
            this.paymentRepository.save(payment);
        } else {
            existingPayment.setStatus(payment.getStatus());
            existingPayment.setStatusDetail(payment.getStatusDetail());
            existingPayment.setPaidAt(payment.getPaidAt());
            this.paymentRepository.save(existingPayment);
        }

        switch (payment.getStatus()) {

            case APPROVED -> {

                if (order.getStatus() == OrderStatus.PAID) {
                    return;
                }

                order.setStatus(OrderStatus.PAID);

                List<Ticket> tickets = this.ticketService.createTickets(order);

                List<TicketData> ticketsData = tickets.stream()
                        .map(t -> new TicketData(
                                t.getQrToken(),
                                t.getTicketType().getName(),
                                t.getTicketType().getEvent().getTitle()
                        ))
                        .toList();

                // Enviar tickets por email
                this.ticketEventPublisher.publishTicketCreated(
                        new PurchaseCompletedEvent(
                                order.getBuyerEmail(),
                                ticketsData
                        )
                );

            }


            case REJECTED, CANCELLED -> {
                if (order.getStatus() == OrderStatus.CANCELLED) {
                    return;
                }
                order.setStatus(OrderStatus.CANCELLED);
            }

            case REFUNDED -> {
                order.setStatus(OrderStatus.REFUNDED);
            }

            default -> {
                order.setStatus(OrderStatus.PENDING);
            }

        }

        this.orderRepository.save(order);

    }

}
