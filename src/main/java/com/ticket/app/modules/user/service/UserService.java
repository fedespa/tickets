package com.ticket.app.modules.user.service;

import com.ticket.app.modules.user.events.UserCreatedEvent;
import com.ticket.app.modules.user.api.request.CreateUserRequest;
import com.ticket.app.modules.user.api.response.CreateUserResponse;
import com.ticket.app.modules.user.events.UserEventPublisher;
import com.ticket.app.modules.user.exceptions.EmailAlreadyExistsException;
import com.ticket.app.modules.user.model.UserEntity;
import com.ticket.app.modules.user.repository.UserRepository;
import com.ticket.app.modules.verificationToken.model.VerificationToken;
import com.ticket.app.modules.verificationToken.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository verificationTokenRepository;
    private final UserEventPublisher userEventPublisher;

    @Transactional
    public CreateUserResponse create(CreateUserRequest createUserRequest) {

        Optional<UserEntity> optionalUser = this.userRepository.findByEmail(createUserRequest.email());

        if (optionalUser.isPresent()) {
            throw new EmailAlreadyExistsException();
        }

        String hashPassword = this.passwordEncoder.encode(createUserRequest.password());

        UserEntity savedUser = UserEntity.builder()
                .email(createUserRequest.email())
                .password(hashPassword)
                .firstName(createUserRequest.firstName())
                .lastName(createUserRequest.lastName())
                .documentNumber(createUserRequest.documentNumber())
                .verified(false)
                .organizerProfile(null)
                .build();

        VerificationToken verificationToken = VerificationToken.builder()
                .token(UUID.randomUUID().toString())
                .user(savedUser)
                .expiration(Instant.now().plus(Duration.ofHours(24)))
                .build();

        this.userRepository.save(savedUser);
        this.verificationTokenRepository.save(verificationToken);

        this.userEventPublisher.publishUserCreated(
                new UserCreatedEvent(
                        savedUser.getId(),
                        savedUser.getEmail(),
                        verificationToken.getToken()
                )
        );

        return new CreateUserResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName()
        );
    }


}
