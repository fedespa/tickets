package com.ticket.app.modules.promotion.repository;

import com.ticket.app.modules.promotion.model.Promotion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    @Query("""
        SELECT p from Promotion p
        WHERE p.ticketType.id = :ticketTypeId
        AND p.active = true
        AND p.validFrom <= :now
        AND (p.validUntil IS NULL OR p.validUntil >= :now)
        AND (p.maxTickets IS NULL OR p.usedTickets < p.maxTickets)
    """)
    List<Promotion> findActivePromotions(
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("now") Instant now
    );

    @Query("""
    SELECT p FROM Promotion p
    WHERE p.ticketType.id IN :ticketTypeIds
      AND p.active = true
      AND p.requiresCoupon = false
      AND (p.validUntil IS NULL OR p.validUntil > :now)
""")
    List<Promotion> findValidPromotions(
            @Param("ticketTypeIds") List<Long> ticketTypeIds,
            @Param("now") Instant now
    );

    @Query("""
        SELECT p FROM Promotion p
        JOIN p.ticketType tt
        WHERE tt.id = :ticketTypeId
            AND p.active = true
            AND p.validFrom <= :now
            AND (p.validUntil IS NULL OR p.validUntil >= :now)
            AND (p.maxTickets IS NULL OR (:quantity + p.usedTickets) <= p.maxTickets)
            AND p.requiresCoupon = false
    """)
    List<Promotion> findValidAutomaticPromotions(
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("now") Instant now,
            @Param("quantity") int quantity,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM Promotion p
        JOIN FETCH p.ticketType t
        JOIN FETCH t.event e
        JOIN FETCH e.organizer o
        WHERE p.id = :id
    """)
    Optional<Promotion> findByIdWithOrganizer(@Param("id") Long id);

}
