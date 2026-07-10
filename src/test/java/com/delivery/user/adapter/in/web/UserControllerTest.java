package com.delivery.user.adapter.in.web;

import com.delivery.user.application.dto.request.CreateUserRequest;
import com.delivery.user.application.dto.request.ChangePasswordRequest;
import com.delivery.user.application.dto.request.UpdateUserRequest;
import com.delivery.user.application.dto.response.MessageResponse;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.usecase.CreateUserUseCase;
import com.delivery.user.application.usecase.DeleteUserUseCase;
import com.delivery.user.application.usecase.GetUserUseCase;
import com.delivery.user.application.usecase.UpdateUserUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(TestSecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateUserUseCase createUserUseCase;

    @MockitoBean
    private GetUserUseCase getUserUseCase;

    @MockitoBean
    private UpdateUserUseCase updateUserUseCase;

    @MockitoBean
    private DeleteUserUseCase deleteUserUseCase;

    @Test
    void shouldCreateUser() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "Maria Silva", "maria@email.com", "123.456.789-00",
                "Str0ng!@#", "11999999999");

        UserResponse response = new UserResponse(
                1L, "Maria Silva", "maria@email.com", "123.456.789-00",
                "+5511999999999", null, null,
                LocalDateTime.now(), null, null);

        when(createUserUseCase.execute(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Maria Silva"))
                .andExpect(jsonPath("$.email").value("maria@email.com"));
    }

    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {
        String invalidJson = """
                {
                    "name": "",
                    "email": "maria@email.com",
                    "cpf": "123.456.789-00",
                    "password": "Str0ng!@#"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenEmailIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "name": "Maria",
                    "email": "invalido",
                    "cpf": "123.456.789-00",
                    "password": "Str0ng!@#"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCpfFormatIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "name": "Maria",
                    "email": "maria@email.com",
                    "cpf": "12345678900",
                    "password": "Str0ng!@#"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "1")
    void shouldGetMe() throws Exception {
        UserResponse response = new UserResponse(
                1L, "Maria Silva", "maria@email.com", "123.456.789-00",
                "+5511999999999", null, null,
                LocalDateTime.now(), null, null);

        when(getUserUseCase.findMe(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(username = "1")
    void shouldUpdateMe() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest("Maria Souza", null, "11988888888");
        UserResponse response = new UserResponse(
                1L, "Maria Souza", "maria@email.com", "123.456.789-00",
                "+5511988888888", null, null,
                LocalDateTime.now(), LocalDateTime.now(), null);

        when(updateUserUseCase.execute(eq(1L), any())).thenReturn(response);

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria Souza"));
    }

    @Test
    @WithMockUser(username = "1")
    void shouldChangePassword() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass1!", "NewStr0ng!");
        doNothing().when(updateUserUseCase).changePassword(eq(1L), eq("OldPass1!"), eq("NewStr0ng!"));

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully"));
    }

    @Test
    @WithMockUser(username = "1")
    void shouldDeleteMe() throws Exception {
        doNothing().when(deleteUserUseCase).execute(1L);

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "1", roles = {"ADMIN"})
    void shouldGetUserByIdAsAdmin() throws Exception {
        UserResponse response = new UserResponse(
                2L, "João", "joao@email.com", "987.654.321-00",
                "+5511988888888", "active", "customer",
                LocalDateTime.now(), null, null);

        when(getUserUseCase.findById(2L, true)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }
}
