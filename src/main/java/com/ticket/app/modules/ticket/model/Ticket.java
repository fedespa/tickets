package com.ticket.app.modules.ticket.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.ticketType.model.TicketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tickets")
@AllArgsConstructor @NoArgsConstructor
@Getter @Setter
@Builder
public class Ticket extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_type_id")
    private TicketType ticketType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @NotNull
    @Column(nullable = false, unique = true)
    private UUID qrToken;

    private Instant usedAt;

}
