package com.delivery.user.application.usecase;

import com.delivery.user.application.dto.request.LoginRequest;
import com.delivery.user.application.dto.response.AuthResponse;

public interface AuthenticateUserUseCase {
    AuthResponse execute(LoginRequest request);
}
