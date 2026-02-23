package com.ticket.app.modules.ticket.repository;

import com.ticket.app.modules.ticket.model.Ticket;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    boolean existsByOrderId(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.ticketType tt
        WHERE t.qrToken = :qrToken
    """)
    Optional<Ticket> findByQrToken(@Param("qrToken") UUID qrToken);

}
