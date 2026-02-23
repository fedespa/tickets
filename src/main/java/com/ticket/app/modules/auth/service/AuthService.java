package com.ticket.app.modules.auth.service;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.infraestructure.jwt.JwtUtils;
import com.ticket.app.infraestructure.tokenHasher.TokenHasher;
import com.ticket.app.modules.auth.api.request.LoginRequest;
import com.ticket.app.modules.auth.api.response.TokensResponse;
import com.ticket.app.modules.auth.dto.TokenUser;
import com.ticket.app.modules.refreshToken.exceptions.TokenInvalidException;
import com.ticket.app.modules.refreshToken.exceptions.TokenNotFoundException;
import com.ticket.app.modules.refreshToken.model.RefreshToken;
import com.ticket.app.modules.refreshToken.repository.RefreshTokenRepository;
import com.ticket.app.modules.user.exceptions.UserException;
import com.ticket.app.modules.user.model.UserEntity;
import com.ticket.app.modules.user.repository.UserRepository;
import com.ticket.app.modules.verificationToken.exceptions.VerificationTokenException;
import com.ticket.app.modules.verificationToken.exceptions.VerificationTokenNotFoundException;
import com.ticket.app.modules.verificationToken.model.VerificationToken;
import com.ticket.app.modules.verificationToken.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenHasher tokenHasher;
    private final VerificationTokenRepository verificationTokenRepository;

    @Override
    @Transactional
    public TokensResponse login(LoginRequest loginRequest){

        Authentication authentication = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                )
        );

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();

        TokenUser tokenUser = new TokenUser(
                customUserDetails.getId(),
                customUserDetails.getUsername(),
                customUserDetails.isVerified()
        );

        String accessToken = this.jwtUtils.generateToken(tokenUser);

        String refreshToken = UUID.randomUUID().toString();
        String hashRefreshToken = this.tokenHasher.hash(refreshToken);

        UserEntity user = customUserDetails.getUser();

        RefreshToken token = RefreshToken.builder()
                .token(hashRefreshToken)
                .user(user)
                .expiresAt(Instant.now().plus(Duration.ofDays(7)))
                .revoked(false)
                .build();

        this.refreshTokenRepository.save(token);

        return new TokensResponse(accessToken, refreshToken);

    }

    @Override
    @Transactional
    public TokensResponse refresh(String refreshToken){
        String hashed = this.tokenHasher.hash(refreshToken);

        RefreshToken token = this.refreshTokenRepository.findByToken(hashed)
                .orElseThrow(TokenNotFoundException::new);

        if (token.isExpired()){
            throw new TokenInvalidException("El token ha expirado");
        }
        if (token.isRevoked()){
            throw new TokenInvalidException("El token ha expirado");
        }

        UserEntity user = token.getUser();

        token.setRevoked(true);
        this.refreshTokenRepository.save(token);

        String newRawRefresh = UUID.randomUUID().toString();
        String newHash = this.tokenHasher.hash(newRawRefresh);

        RefreshToken newToken = RefreshToken.builder()
                .token(newHash)
                .user(user)
                .expiresAt(Instant.now().plus(Duration.ofDays(7)))
                .revoked(false)
                .build();

        this.refreshTokenRepository.save(newToken);

        TokenUser tokenUser = new TokenUser(
                user.getId(),
                user.getEmail(),
                user.isVerified()
        );
        String accessToken = this.jwtUtils.generateToken(tokenUser);

        return new TokensResponse(accessToken, newRawRefresh);

    }

    @Override
    @Transactional
    public void verify(String token) {
        VerificationToken verificationToken = this.verificationTokenRepository.findByTokenWithUser(token)
                .orElseThrow(VerificationTokenNotFoundException::new);

        if (!verificationToken.isValid()){
            throw new VerificationTokenException("Token ha expirado o ya ha sido usado.");
        }

        UserEntity user = verificationToken.getUser();

        if (user.isVerified()) {
            throw new UserException("El usuario ya esta verificado.");
        }

        user.verify();
        verificationToken.markAsUsed();
    }

}
