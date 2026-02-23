package com.ticket.app.modules.ticket.service;

import com.ticket.app.infraestructure.notification.EmailService;
import com.ticket.app.infraestructure.ticketing.QRCodeService;
import com.ticket.app.infraestructure.ticketing.TicketPdfService;
import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.order.model.OrderItem;
import com.ticket.app.modules.ticket.api.dto.TicketData;
import com.ticket.app.modules.ticket.api.dto.TicketWithQr;
import com.ticket.app.modules.ticket.api.request.CheckInRequest;
import com.ticket.app.modules.ticket.api.response.CheckInResponse;
import com.ticket.app.modules.ticket.event.PurchaseCompletedEvent;
import com.ticket.app.modules.ticket.exception.TemporaryTicketException;
import com.ticket.app.modules.ticket.exception.TicketNotFoundException;
import com.ticket.app.modules.ticket.model.Ticket;
import com.ticket.app.modules.ticket.model.TicketStatus;
import com.ticket.app.modules.ticket.repository.TicketRepository;
import com.ticket.app.modules.ticketType.model.TicketType;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService implements ITicketService {

    private final TicketRepository ticketRepository;
    private final QRCodeService qrCodeService;
    private final TicketPdfService ticketPdfService;
    private final EmailService emailService;

    @Override
    @Transactional
    public List<Ticket> createTickets(Order order) {

        if (this.ticketRepository.existsByOrderId(order.getId())) {
            return null;
        }

        List<OrderItem> orderItems = order.getOrderItems();

        List<Ticket> tickets = new ArrayList<>();

        for (OrderItem item : orderItems) {
            int quantity = item.getAmount();
            TicketType ticketType = item.getTicketType();

            for (int x = 0; x < quantity; x++) {

                Ticket ticket = Ticket.builder()
                        .ticketType(ticketType)
                        .order(order)
                        .status(TicketStatus.ACTIVE)
                        .qrToken(UUID.randomUUID())
                        .build();

                tickets.add(ticket);

            }
        }

        this.ticketRepository.saveAll(tickets);

        return tickets;

    }

    @Override
    public void generateQrAndSendPdf(PurchaseCompletedEvent event) {
        try {
            List<TicketWithQr> ticketsWithQr = new ArrayList<>();

            for (TicketData ticket : event.tickets()) {

                byte[] qr = this.qrCodeService.generateQRCode(
                        ticket.qrToken().toString(),
                        250,
                        250
                );

                ticketsWithQr.add(
                        new TicketWithQr(
                                ticket.eventName(),
                                ticket.ticketName(),
                                qr
                        )
                );
            }

            byte[] pdf = this.ticketPdfService.generatePdf(ticketsWithQr);

            this.emailService.sendTickets(event.userEmail(), pdf);
        } catch (MessagingException ex) {
            throw new TemporaryTicketException("Error enviando email", ex);
        } catch (Exception ex) {
            throw new TemporaryTicketException("Error generando PDF", ex);
        }

    }

    @Override
    @Transactional
    public CheckInResponse validateTicket(CheckInRequest request) {
        Ticket ticket = this.ticketRepository.findByQrToken(request.qrToken())
                .orElseThrow(() -> new TicketNotFoundException("Ticket no encontrado."));

        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            return new CheckInResponse(
                    false,
                    "Ticket no válido.",
                    null,
                    null
            );
        }

        if (ticket.getUsedAt() != null) {
            return new CheckInResponse(
                    false,
                    "Ticket ya utilizado.",
                    ticket.getTicketType().getName(),
                    ticket.getUsedAt()
            );
        }

        ticket.setUsedAt(Instant.now());
        ticket.setStatus(TicketStatus.USED);

        return new CheckInResponse(
                true,
                "Ingreso permitido",
                ticket.getTicketType().getName(),
                ticket.getUsedAt()
        );
    }

}
