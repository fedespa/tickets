package com.ticket.app.modules.event.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.event.api.request.CreateEventRequest;
import com.ticket.app.modules.event.api.response.CreateEventResponse;
import com.ticket.app.modules.event.api.response.EventDetailsDTO;
import com.ticket.app.modules.event.api.response.EventViewDTO;
import com.ticket.app.modules.event.service.IEventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final IEventService eventService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<CreateEventResponse> createEvent(
            @Valid @RequestPart(value = "data") CreateEventRequest request,
            @RequestPart(value = "coverImage", required = true) MultipartFile coverImageFile,
            @AuthenticationPrincipal CustomUserDetails user
    ) throws IOException {

        Long organizerId = user.getOrganizerId();

        CreateEventResponse response = this.eventService.createEvent(request, coverImageFile, organizerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<?> publishEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ){
        Long organizerId = userDetails.getOrganizerId();
        this.eventService.publishEvent(id, organizerId);

        return ResponseEntity.ok().build();

    }

    @GetMapping
    public ResponseEntity<Page<EventViewDTO>> getActiveEvents(@RequestParam(name = "page", defaultValue = "0") int page){
        return ResponseEntity.ok(this.eventService.getActiveEvents(page));
    };

    @GetMapping("/{id}")
    public ResponseEntity<EventDetailsDTO> getEventDetails(@PathVariable Long id){

        return ResponseEntity.ok(this.eventService.getEventWithDetails(id));

    }



}
