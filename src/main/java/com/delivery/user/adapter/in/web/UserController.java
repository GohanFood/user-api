package com.delivery.user.adapter.in.web;

import com.delivery.user.application.dto.request.ChangePasswordRequest;
import com.delivery.user.application.dto.request.CreateUserRequest;
import com.delivery.user.application.dto.request.UpdateUserRequest;
import com.delivery.user.application.dto.response.MessageResponse;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.usecase.CreateUserUseCase;
import com.delivery.user.application.usecase.DeleteUserUseCase;
import com.delivery.user.application.usecase.GetUserUseCase;
import com.delivery.user.application.usecase.UpdateUserUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase,
                          GetUserUseCase getUserUseCase,
                          UpdateUserUseCase updateUserUseCase,
                          DeleteUserUseCase deleteUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = createUserUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(Principal principal) {
        Long userId = getUserIdFromPrincipal(principal);
        UserResponse response = getUserUseCase.findMe(userId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateMe(Principal principal,
                                                  @Valid @RequestBody UpdateUserRequest request) {
        Long userId = getUserIdFromPrincipal(principal);
        UserResponse response = updateUserUseCase.execute(userId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<MessageResponse> changePassword(Principal principal,
                                                           @Valid @RequestBody ChangePasswordRequest request) {
        Long userId = getUserIdFromPrincipal(principal);
        updateUserUseCase.changePassword(userId, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(new MessageResponse("Password updated successfully"));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(Principal principal) {
        Long userId = getUserIdFromPrincipal(principal);
        deleteUserUseCase.execute(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse response = getUserUseCase.findById(id, true);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromPrincipal(Principal principal) {
        return Long.valueOf(principal.getName());
    }
}
