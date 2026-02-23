package com.ticket.app.modules.event.repository;

import com.ticket.app.modules.event.model.Event;
import com.ticket.app.modules.event.model.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findById(Long id);

    @Query("""
        SELECT DISTINCT e FROM Event e
        LEFT JOIN FETCH e.ticketTypes t
        WHERE e.id = :id
    """)
    Optional<Event> findByIdWithTicketTypes(@Param("id") Long id);

    @Query("""
        SELECT e FROM Event e
        WHERE e.startAt > :now
        AND e.status = :status
        ORDER BY e.startAt ASC
    """)
    Page<Event> findAllActives(
            @Param("now") Instant now,
            @Param("status") EventStatus status,
            Pageable pageable
    );


}
