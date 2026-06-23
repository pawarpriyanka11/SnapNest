package com.snapnest.photos.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class AlbumDto {

    public record CreateRequest(
            @NotBlank String name,
            String description
    ) {}

    public record UpdateRequest(
            @NotBlank String name,
            String description
    ) {}

    public record Response(
            Long id,
            String name,
            String description,
            Long coverPhotoId,
            int photoCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}
