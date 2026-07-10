package com.delivery.user.application.usecase;

import com.delivery.user.application.dto.request.CreateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;

public interface CreateUserUseCase {
    UserResponse execute(CreateUserRequest request);
}
