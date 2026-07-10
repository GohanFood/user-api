package com.delivery.user.application.usecase;

import com.delivery.user.application.dto.request.UpdateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;

public interface UpdateUserUseCase {
    UserResponse execute(Long userId, UpdateUserRequest request);
    void changePassword(Long userId, String currentPassword, String newPassword);
}
