package com.ticket.app.modules.ticket.api.controller;

import com.ticket.app.modules.ticket.api.request.CheckInRequest;
import com.ticket.app.modules.ticket.api.response.CheckInResponse;
import com.ticket.app.modules.ticket.service.ITicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ValidateTicketController {

    private final ITicketService ticketService;

    @PostMapping("/check-in/validate")
    public ResponseEntity<CheckInResponse> validateTicket(@Valid @RequestBody CheckInRequest request) {
        CheckInResponse response = this.ticketService.validateTicket(request);

        return ResponseEntity.ok(response);
    }

}
