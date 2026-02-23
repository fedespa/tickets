package com.ticket.app.modules.order.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.ticketType.model.TicketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_type_id")
    private TicketType ticketType;

    @NotNull
    private Integer amount;

    private BigDecimal unitPrice;
    private BigDecimal discountedUnitPrice;

    private BigDecimal subTotal;
    private BigDecimal finalPrice;

    @ManyToOne
    @JoinColumn(name = "applied_promotion_id")
    private Promotion appliedPromotion;

}
