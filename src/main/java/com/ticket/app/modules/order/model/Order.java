package com.ticket.app.modules.order.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.payment.model.Payment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private OrderStatus status;

    private Instant expiresAt;

    private String buyerEmail;
    private String buyerName;
    private String buyerDocumentNumber;

    @NotNull
    private BigDecimal total;

    @OneToMany(mappedBy = "order")
    private List<Payment> payments = new ArrayList<>();

    private String externalReferenceId;
    private String preferenceId;

    public void addItem(OrderItem item) {
        this.orderItems.add(item);
        item.setOrder(this);
    }

    public void addPayment(Payment payment){
        this.payments.add(payment);
        payment.setOrder(this);
    }

}

// para cron job, solo tocar ordenes PENDING, definir time to live, si ya esta confirmed o cancelled no hacer nada, liberar stock,