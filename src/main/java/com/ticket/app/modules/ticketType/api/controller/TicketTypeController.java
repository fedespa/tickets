package com.ticket.app.modules.ticketType.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.ticketType.api.response.TicketTypeDTO;
import com.ticket.app.modules.ticketType.api.request.CreateTicketTypeRequest;
import com.ticket.app.modules.ticketType.service.ITicketTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events/{eventId}/tickets")
@RequiredArgsConstructor
public class TicketTypeController {

    private final ITicketTypeService ticketService;

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<TicketTypeDTO> createTicket(
            @PathVariable Long eventId,
            @Valid @RequestBody CreateTicketTypeRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long organizerId = userDetails.getOrganizerId();

        TicketTypeDTO response = this.ticketService.createTicket(eventId, request, organizerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


}
