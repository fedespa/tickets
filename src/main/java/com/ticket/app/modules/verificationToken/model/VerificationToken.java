package com.ticket.app.modules.verificationToken.model;

import com.ticket.app.modules.audit.TraceableEntity;
import com.ticket.app.modules.user.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "verification_tokens")
@Getter @Setter @Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationToken extends TraceableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    private Instant expiration;

    private Instant usedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    public boolean isValid() {
        return this.usedAt == null && this.expiration.isAfter(Instant.now());
    }

    public void markAsUsed(){
        this.usedAt = Instant.now();
    }

}
