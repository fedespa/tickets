package com.ticket.app.modules.organizer.api.controller;

import com.ticket.app.modules.organizer.api.request.CreateOrganizerRequest;
import com.ticket.app.modules.organizer.api.response.CreateOrganizerResponse;
import com.ticket.app.modules.organizer.service.IOrganizerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/organizers")
@RequiredArgsConstructor
public class OrganizerController {

    private final IOrganizerService organizerService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreateOrganizerResponse> createOrganizerProfile(
            @Valid @RequestPart(name = "request", required = true) CreateOrganizerRequest request,
            @RequestPart(name = "coverImage", required = false) MultipartFile coverImage,
            @RequestPart(name = "logoImage", required = false) MultipartFile logoImage
    ) {
        CreateOrganizerResponse response = this.organizerService.createOrganizerProfile(request, coverImage, logoImage);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
