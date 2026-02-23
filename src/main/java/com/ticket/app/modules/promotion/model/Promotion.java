package com.ticket.app.modules.promotion.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.ticketType.model.TicketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "promotions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Promotion extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PromotionType type;

    private Integer buyQuantity;
    private Integer payQuantity;

    private BigDecimal percentage;

    @NotNull
    private boolean requiresCoupon;

    private Integer maxTickets;

    @NotNull
    @Column(nullable = false)
    private int usedTickets = 0;

    @NotNull
    private Instant validFrom;

    private Instant validUntil;

    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private TicketType ticketType;


}
