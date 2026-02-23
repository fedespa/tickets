package com.ticket.app.modules.coupon.repository;

import com.ticket.app.modules.coupon.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    @Query("""
        SELECT c FROM Coupon c
        WHERE c.code = :couponCode
            AND (c.expiresAt IS NULL OR c.expiresAt > :now)
            AND (c.maxUses IS NULL OR c.usedCount < c.maxUses)
    """)
    Optional<Coupon> findValidCoupon(
            @Param("couponCode") String couponCode,
            @Param("now") Instant now
    );

    @Query("""
    SELECT c FROM Coupon c
    JOIN FETCH c.promotion p
    JOIN FETCH p.ticketType t
    WHERE c.code = :code
      AND t.id = :ticketTypeId
      AND p.active = true
      AND (c.expiresAt IS NULL OR c.expiresAt > :now)
""")
    Optional<Coupon> findValidCouponForTicket(
            String code,
            Long ticketTypeId,
            Instant now
    );

    @Query("""
        SELECT c FROM Coupon c
        JOIN FETCH c.promotion p
        JOIN FETCH p.ticketType t
        JOIN FETCH t.event e
        JOIN FETCH e.organizer o
        WHERE c.id = :id AND o.id = :organizerId
    """)
    Optional<Coupon> findCouponByIdWithOrganizer(@Param("id") Long id,@Param("organizerId") Long organizerId);

    Optional<Coupon> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

}
