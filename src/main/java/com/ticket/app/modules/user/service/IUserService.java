package com.ticket.app.modules.user.service;

import com.ticket.app.modules.user.api.request.CreateUserRequest;
import com.ticket.app.modules.user.api.response.CreateUserResponse;

public interface IUserService {

    CreateUserResponse create(CreateUserRequest createUserRequest);

}
