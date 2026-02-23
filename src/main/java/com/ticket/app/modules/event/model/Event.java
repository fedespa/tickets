package com.ticket.app.modules.event.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.event.exceptions.EventException;
import com.ticket.app.modules.organizer.model.OrganizerProfile;
import com.ticket.app.modules.ticketType.model.TicketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "events")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Event extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 50)
    private String title;
    @NotNull
    @Size(min = 1, max = 500)
    private String description;

    @NotNull
    private Instant startAt;
    @NotNull
    private Instant endAt;

    private String address;
    private String city;
    private String country;

    @NotNull
    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id")
    private OrganizerProfile organizer;

    @NotBlank
    private String coverImageUrl;

    @OneToMany(
            mappedBy = "event",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private Set<TicketType> ticketTypes = new HashSet<>();

    public void publish(){
        if (status != EventStatus.DRAFT) {
            throw new EventException("No se puede publicar un evento que no está en borrador (DRAFT).");
        }

        if (startAt.isBefore(Instant.now())) {
            throw new EventException("No se puede publicar un evento que ya comenzó o pasó.");
        }

        this.status = EventStatus.PUBLISHED;
    }

    public boolean hasStarted(){
        return this.startAt.isBefore(Instant.now());
    }



}
