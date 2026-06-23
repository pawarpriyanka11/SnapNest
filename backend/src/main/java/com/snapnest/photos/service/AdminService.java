package com.snapnest.photos.service;

import com.snapnest.photos.dto.AdminDto;
import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.entity.Role;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.entity.UserStatus;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.mapper.UserMapper;
import com.snapnest.photos.repository.AlbumRepository;
import com.snapnest.photos.repository.PhotoRepository;
import com.snapnest.photos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final PhotoRepository photoRepository;
    private final AlbumRepository albumRepository;
    private final UserMapper userMapper;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public AdminDto.PlatformStats getStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countActiveUsers();
        long totalPhotos = photoRepository.countAllPhotos();
        long totalAlbums = albumRepository.count();
        Long storageUsed = userRepository.totalStorageUsed();
        return new AdminDto.PlatformStats(totalUsers, activeUsers, totalPhotos, totalAlbums,
                storageUsed != null ? storageUsed : 0L);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuthDto.UserResponse> getUsers(Pageable pageable) {
        return PageResponse.of(userRepository.findAll(pageable).map(userMapper::toUserResponse));
    }

    public AuthDto.UserResponse updateUser(Long userId, AdminDto.UpdateUserRequest request, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.role() != null) user.setRole(Role.valueOf(request.role()));
        if (request.status() != null) user.setStatus(UserStatus.valueOf(request.status()));
        if (request.storageQuota() != null) user.setStorageQuota(request.storageQuota());
        User saved = userRepository.save(user);
        auditService.log(adminId, "ADMIN_UPDATE_USER", "User", userId, null, null);
        return userMapper.toUserResponse(saved);
    }

    public void deleteUser(Long userId, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        userRepository.delete(user);
        auditService.log(adminId, "ADMIN_DELETE_USER", "User", userId, null, null);
    }

    public AuthDto.UserResponse disableUser(Long userId, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setStatus(UserStatus.DISABLED);
        auditService.log(adminId, "ADMIN_DISABLE_USER", "User", userId, null, null);
        return userMapper.toUserResponse(userRepository.save(user));
    }
}
