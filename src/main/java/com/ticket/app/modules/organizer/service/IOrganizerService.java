package com.ticket.app.modules.organizer.service;

import com.ticket.app.modules.organizer.api.request.CreateOrganizerRequest;
import com.ticket.app.modules.organizer.api.response.CreateOrganizerResponse;
import org.springframework.web.multipart.MultipartFile;

public interface IOrganizerService {

    CreateOrganizerResponse createOrganizerProfile(
            CreateOrganizerRequest request,
            MultipartFile coverImageFile,
            MultipartFile logoImageFile
    );

}
