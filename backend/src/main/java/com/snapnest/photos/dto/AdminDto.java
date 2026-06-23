package com.snapnest.photos.dto;

import java.time.LocalDateTime;

public class AdminDto {

    public record PlatformStats(
            long totalUsers,
            long activeUsers,
            long totalPhotos,
            long totalAlbums,
            long totalStorageUsed
    ) {}

    public record UpdateUserRequest(
            String firstName,
            String lastName,
            String role,
            String status,
            Long storageQuota
    ) {}
}
