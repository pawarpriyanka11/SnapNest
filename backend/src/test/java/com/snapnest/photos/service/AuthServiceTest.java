package com.snapnest.photos.service;

import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.entity.Role;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.entity.UserStatus;
import com.snapnest.photos.exception.ValidationException;
import com.snapnest.photos.mapper.UserMapper;
import com.snapnest.photos.repository.PasswordResetTokenRepository;
import com.snapnest.photos.repository.RefreshTokenRepository;
import com.snapnest.photos.repository.UserRepository;
import com.snapnest.photos.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @Mock AuthenticationManager authenticationManager;
    @Mock UserMapper userMapper;
    @Mock AuditService auditService;

    @InjectMocks AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@example.com").password("encoded")
                .role(Role.USER).status(UserStatus.ACTIVE).build();
    }

    @Test
    void register_shouldThrow_whenEmailAlreadyExists() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);
        assertThatThrownBy(() -> authService.register(
                new AuthDto.RegisterRequest("John", "Doe", "john@example.com", "password123")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void register_shouldSucceed_withNewEmail() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(any())).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh-token");
        when(userMapper.toUserResponse(any())).thenReturn(
                new AuthDto.UserResponse(1L, "John", "Doe", "john@example.com",
                        Role.USER, UserStatus.ACTIVE, 0L, 5368709120L, null));
        when(refreshTokenRepository.save(any())).thenReturn(null);

        AuthDto.TokenResponse response = authService.register(
                new AuthDto.RegisterRequest("John", "Doe", "john@example.com", "password123"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void login_shouldReturnTokens_withValidCredentials() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateAccessToken(any())).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh-token");
        when(userMapper.toUserResponse(any())).thenReturn(
                new AuthDto.UserResponse(1L, "John", "Doe", "john@example.com",
                        Role.USER, UserStatus.ACTIVE, 0L, 5368709120L, null));
        when(refreshTokenRepository.save(any())).thenReturn(null);

        AuthDto.TokenResponse response = authService.login(
                new AuthDto.LoginRequest("john@example.com", "password123"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        verify(authenticationManager).authenticate(any());
    }
}
