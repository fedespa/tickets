package com.ticket.app.modules.auth.api.controller;

import com.ticket.app.modules.auth.api.request.LoginRequest;
import com.ticket.app.modules.auth.api.response.AccessTokenResponse;
import com.ticket.app.modules.auth.api.response.TokensResponse;
import com.ticket.app.modules.auth.service.IAuthService;
import com.ticket.app.modules.user.api.request.CreateUserRequest;
import com.ticket.app.modules.user.api.response.CreateUserResponse;
import com.ticket.app.modules.user.service.IUserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;
    private final IAuthService authService;

    @Value("${front.api.url}")
    private String frontUrl;

    @PostMapping("/register")
    public ResponseEntity<CreateUserResponse> createUser(@Valid @RequestBody CreateUserRequest createUserRequest) {
        CreateUserResponse response = this.userService.create(createUserRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AccessTokenResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletResponse response
    ) {

        TokensResponse tokensResponse = this.authService.login(loginRequest);

        ResponseCookie cookie = ResponseCookie.from("refresh_token", tokensResponse.refreshToken())
                .httpOnly(true)
                .secure(false) // TRUE EN PROD
                .path("/")
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(
                new AccessTokenResponse(tokensResponse.accessToken())
        );

    }

    @PostMapping("/refresh")
    public ResponseEntity<AccessTokenResponse> refresh(
            @CookieValue("refresh_token") String refreshToken
    ){
        TokensResponse tokensResponse = this.authService.refresh(refreshToken);

        return ResponseEntity.ok(
                new AccessTokenResponse(tokensResponse.accessToken())
        );
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify(
            @RequestParam(name = "token", required = true) String token
    ){
        this.authService.verify(token);

        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(this.frontUrl + "/email-verificado"))
                .build();
    }



}
