package com.ticket.app.modules.ticketType.service;

import com.ticket.app.modules.event.exceptions.EventException;
import com.ticket.app.modules.event.exceptions.EventHasStartedException;
import com.ticket.app.modules.event.exceptions.EventNotFoundException;
import com.ticket.app.modules.event.exceptions.UnauthorizedEventException;
import com.ticket.app.modules.event.model.Event;
import com.ticket.app.modules.event.model.EventStatus;
import com.ticket.app.modules.event.repository.EventRepository;
import com.ticket.app.modules.ticketType.api.response.TicketTypeDTO;
import com.ticket.app.modules.ticketType.api.request.CreateTicketTypeRequest;
import com.ticket.app.modules.ticketType.model.TicketType;
import com.ticket.app.modules.ticketType.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketTypeService implements ITicketTypeService {

    private final EventRepository eventRepository;
    private final TicketTypeRepository ticketTypeRepository;

    public TicketTypeDTO createTicket(Long eventId, CreateTicketTypeRequest request, Long organizerId) {
        Event event = this.eventRepository.findById(eventId)
                .orElseThrow(EventNotFoundException::new);

        if (!event.getOrganizer().getId().equals(organizerId)) {
            throw new UnauthorizedEventException("No eres el creador del evento");
        }

        if (event.hasStarted()) {
            throw new EventHasStartedException("El evento ya comenzó.");
        }

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.FINISHED) {
            throw new EventException("El evento no está disponible.");
        }

        TicketType ticketType = TicketType.builder()
                .name(request.name())
                .price(request.price())
                .availableStock(request.availableStock())
                .event(event)
                .build();

        this.ticketTypeRepository.save(ticketType);

        return new TicketTypeDTO(
                ticketType.getId(),
                ticketType.getName(),
                ticketType.getPrice(),
                ticketType.getAvailableStock()
        );

    }

}
