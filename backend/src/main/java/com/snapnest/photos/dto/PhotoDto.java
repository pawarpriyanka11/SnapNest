package com.snapnest.photos.dto;

import java.time.LocalDateTime;

public class PhotoDto {

    public record Response(
            Long id,
            Long albumId,
            String fileName,
            String originalName,
            String contentType,
            Long fileSize,
            String fileUrl,
            Boolean isFavorite,
            LocalDateTime uploadDate
    ) {}

    public record MoveRequest(Long albumId) {}
}
