package com.ticket.app.modules.ticketType.service;

import com.ticket.app.modules.ticketType.api.request.CreateTicketTypeRequest;
import com.ticket.app.modules.ticketType.api.response.TicketTypeDTO;


public interface ITicketTypeService {

    TicketTypeDTO createTicket(Long eventId, CreateTicketTypeRequest request, Long organizerId);

}
