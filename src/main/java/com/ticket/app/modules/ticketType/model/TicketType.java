package com.ticket.app.modules.ticketType.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.event.model.Event;
import com.ticket.app.modules.promotion.model.Promotion;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "ticket_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketType extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    @Positive
    private BigDecimal price;

    @NotNull
    @PositiveOrZero
    private Integer availableStock;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Version
    private Long version;

    @OneToMany(
            mappedBy = "ticketType",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private Set<Promotion> promotions = new HashSet<>();

    public void discountStock(int amount){
        if (this.availableStock < amount){
            // lanzar error
        }

        this.availableStock -= amount;
    }

}
