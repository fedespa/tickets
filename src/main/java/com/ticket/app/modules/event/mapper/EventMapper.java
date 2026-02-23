package com.ticket.app.modules.event.mapper;

import com.ticket.app.modules.event.api.response.CreateEventResponse;
import com.ticket.app.modules.event.model.Event;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface EventMapper {

    CreateEventResponse toResponse(Event event);

}
