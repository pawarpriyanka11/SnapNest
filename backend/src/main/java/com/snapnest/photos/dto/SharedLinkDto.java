package com.snapnest.photos.dto;

import java.time.LocalDateTime;

public class SharedLinkDto {

    public record CreateRequest(Long photoId, LocalDateTime expiryDate) {}

    public record Response(
            Long id,
            Long photoId,
            String token,
            String shareUrl,
            LocalDateTime expiryDate,
            Boolean isActive,
            LocalDateTime createdAt
    ) {}
}
