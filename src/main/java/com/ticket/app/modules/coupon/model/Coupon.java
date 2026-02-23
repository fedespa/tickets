package com.ticket.app.modules.coupon.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.promotion.model.Promotion;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coupon extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 4, max = 20)
    @Column(unique = true)
    private String code;

    private Instant expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    private Integer maxUses;

    @Version
    private int usedCount;

    public void validateCoupon(){
        if (this.expiresAt.isBefore(Instant.now())){
            throw new IllegalStateException("El cupón ya está expirado");
        }
    }

    public void expireCoupon(){
        this.expiresAt = Instant.now().plusSeconds(10);
    }

}
