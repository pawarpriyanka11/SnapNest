package com.snapnest.photos.service;

import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.entity.*;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.exception.UnauthorizedException;
import com.snapnest.photos.exception.ValidationException;
import com.snapnest.photos.mapper.UserMapper;
import com.snapnest.photos.repository.*;
import com.snapnest.photos.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final AuditService auditService;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiry;

    public AuthDto.TokenResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ValidationException("Email already registered");
        }
        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);
        auditService.log(user.getId(), "USER_REGISTERED");
        return generateTokenResponse(user);
    }

    public AuthDto.TokenResponse login(AuthDto.LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        refreshTokenRepository.deleteByUserId(user.getId());
        auditService.log(user.getId(), "USER_LOGIN");
        return generateTokenResponse(user);
    }

    public AuthDto.TokenResponse refreshToken(AuthDto.RefreshRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (stored.isExpired()) {
            refreshTokenRepository.delete(stored);
            throw new UnauthorizedException("Refresh token expired");
        }
        User user = stored.getUser();
        refreshTokenRepository.delete(stored);
        return generateTokenResponse(user);
    }

    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
        auditService.log(userId, "USER_LOGOUT");
    }

    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            passwordResetTokenRepository.deleteByUserId(user.getId());
            PasswordResetToken token = PasswordResetToken.builder()
                    .user(user)
                    .token(UUID.randomUUID().toString())
                    .expiresAt(LocalDateTime.now().plusHours(1))
                    .build();
            passwordResetTokenRepository.save(token);
            // Email sending would be triggered here via MailService
        });
    }

    public void resetPassword(AuthDto.ResetPasswordRequest request) {
        PasswordResetToken token = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new ValidationException("Invalid or expired reset token"));
        if (token.isExpired() || token.getUsed()) {
            throw new ValidationException("Reset token has expired");
        }
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        token.setUsed(true);
        passwordResetTokenRepository.save(token);
        auditService.log(user.getId(), "PASSWORD_RESET");
    }

    private AuthDto.TokenResponse generateTokenResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshTokenStr = jwtUtil.generateRefreshToken(user);
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenStr)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiry / 1000))
                .build();
        refreshTokenRepository.save(refreshToken);
        return AuthDto.TokenResponse.of(accessToken, refreshTokenStr, userMapper.toUserResponse(user));
    }
}
