package com.ticket.app.modules.organizer.service;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.infraestructure.s3.FileUploadService;
import com.ticket.app.infraestructure.s3.IS3Service;
import com.ticket.app.modules.organizer.api.request.CreateOrganizerRequest;
import com.ticket.app.modules.organizer.api.response.CreateOrganizerResponse;
import com.ticket.app.modules.organizer.exceptions.AlreadyOrganizerException;
import com.ticket.app.modules.organizer.model.OrganizerProfile;
import com.ticket.app.modules.user.model.UserEntity;
import com.ticket.app.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizerService implements IOrganizerService {

    private final UserRepository userRepository;
    private final FileUploadService fileUploadService;

    @Value("${aws.s3.organizers.bucket}")
    private String organizersBucket;

    @Transactional
    public CreateOrganizerResponse createOrganizerProfile(
            CreateOrganizerRequest request,
            MultipartFile coverImage,
            MultipartFile logoImage
    ) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails)) {
            throw new IllegalStateException("Usuario no autenticado");
        }

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        UserEntity user = userDetails.getUser();

        boolean hasOrganizerProfile = userDetails.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ORGANIZER"));

        if (hasOrganizerProfile || user.getOrganizerProfile() != null) {
            throw new AlreadyOrganizerException("Ya existe un organizer con el usuario");
        }

        String coverUrl = this.fileUploadService.uploadFile(coverImage, this.organizersBucket);
        String logoUrl = this.fileUploadService.uploadFile(logoImage, this.organizersBucket);

        OrganizerProfile organizerProfile = OrganizerProfile.builder()
                .displayName(request.displayName())
                .bio(request.bio())
                .phoneContact(request.phoneContact())
                .logoUrl(logoUrl)
                .coverImageUrl(coverUrl)
                .instagramUrl(request.instagramUrl())
                .facebookUrl(request.facebookUrl())
                .twitterUrl(request.twitterUrl())
                .linkedinUrl(request.linkedinUrl())
                .build();

        user.setOrganizerProfile(organizerProfile);

        this.userRepository.save(user);

        return new CreateOrganizerResponse(
                organizerProfile.getDisplayName(),
                organizerProfile.getBio(),
                organizerProfile.getPhoneContact(),
                organizerProfile.getLogoUrl(),
                organizerProfile.getCoverImageUrl(),
                organizerProfile.getInstagramUrl(),
                organizerProfile.getFacebookUrl(),
                organizerProfile.getTwitterUrl(),
                organizerProfile.getLinkedinUrl()
        );

    }

}
