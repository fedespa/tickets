package com.ticket.app.modules.organizer.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.user.model.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "organizer_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizerProfile extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @NotBlank
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String displayName;

    @Size(max = 500)
    private String bio;

    @Size(max = 50)
    private String phoneContact;

    @Size(max = 255)
    private String logoUrl;
    @Size(max = 255)
    private String coverImageUrl;

    @Size(max = 255)
    private String instagramUrl;

    @Size(max = 255)
    private String facebookUrl;

    @Size(max = 255)
    private String twitterUrl;

    @Size(max = 255)
    private String linkedinUrl;

}
