package com.ticket.app.modules.event.service;

import com.ticket.app.modules.event.api.request.CreateEventRequest;
import com.ticket.app.modules.event.api.response.CreateEventResponse;
import com.ticket.app.modules.event.api.response.EventDetailsDTO;
import com.ticket.app.modules.event.api.response.EventViewDTO;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IEventService {

    CreateEventResponse createEvent(CreateEventRequest request, MultipartFile coverImageFile, Long organizerId) throws IOException;
    void publishEvent(Long id, Long organizerId);

    Page<EventViewDTO> getActiveEvents(int page);

    EventDetailsDTO getEventWithDetails(Long id);

}
