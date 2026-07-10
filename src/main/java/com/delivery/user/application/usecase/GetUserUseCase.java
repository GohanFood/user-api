package com.delivery.user.application.usecase;

import com.delivery.user.application.dto.response.UserResponse;

public interface GetUserUseCase {
    UserResponse findById(Long id, boolean isAdmin);
    UserResponse findMe(Long userId);
}
