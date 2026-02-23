package com.ticket.app.modules.refreshToken.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.user.model.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Builder
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefreshToken extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String token;

    @NotNull
    private Instant expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @NotNull
    private boolean revoked;

    public boolean isExpired(){
        return expiresAt.isBefore(Instant.now());
    }

}
