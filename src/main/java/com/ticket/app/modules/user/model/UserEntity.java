package com.ticket.app.modules.user.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.organizer.model.OrganizerProfile;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Size(min = 4, max = 100)
    private String password;

    private boolean verified;

    @NotBlank
    @Column(length = 30, unique = true, nullable = false)
    private String documentNumber;

    @OneToOne(mappedBy = "userEntity", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private OrganizerProfile organizerProfile;

    public void setOrganizerProfile(OrganizerProfile profile){
        this.organizerProfile = profile;
        if (profile != null){
            profile.setUserEntity(this);
        }
    }

    public void verify(){
        this.verified = true;
    }

}
