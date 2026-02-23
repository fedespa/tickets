package com.ticket.app.modules.auth.service;

import com.ticket.app.modules.auth.api.request.LoginRequest;
import com.ticket.app.modules.auth.api.response.TokensResponse;

public interface IAuthService {

    TokensResponse login(LoginRequest loginRequest);
    TokensResponse refresh(String refreshToken);
    void verify(String token);

}
