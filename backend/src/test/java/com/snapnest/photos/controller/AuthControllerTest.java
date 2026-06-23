package com.snapnest.photos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.entity.Role;
import com.snapnest.photos.entity.UserStatus;
import com.snapnest.photos.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean AuthService authService;

    private final AuthDto.UserResponse mockUser = new AuthDto.UserResponse(
            1L, "John", "Doe", "john@example.com",
            Role.USER, UserStatus.ACTIVE, 0L, 5368709120L, LocalDateTime.now());

    @Test
    void register_shouldReturn201_withValidBody() throws Exception {
        when(authService.register(any())).thenReturn(
                AuthDto.TokenResponse.of("access", "refresh", mockUser));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthDto.RegisterRequest("John", "Doe", "john@example.com", "password123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void register_shouldReturn400_withInvalidEmail() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthDto.RegisterRequest("John", "Doe", "not-an-email", "password123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_shouldReturn200_withValidCredentials() throws Exception {
        when(authService.login(any())).thenReturn(
                AuthDto.TokenResponse.of("access", "refresh", mockUser));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthDto.LoginRequest("john@example.com", "password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }
}
