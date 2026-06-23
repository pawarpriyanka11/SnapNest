package com.snapnest.photos.controller;

import com.snapnest.photos.dto.AlbumDto;
import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.service.AlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/albums")
@RequiredArgsConstructor
@Tag(name = "Albums")
public class AlbumController {

    private final AlbumService albumService;

    @PostMapping
    @Operation(summary = "Create a new album")
    public ResponseEntity<AlbumDto.Response> create(
            @Valid @RequestBody AlbumDto.CreateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.create(request, user.getId()));
    }

    @GetMapping
    @Operation(summary = "Get all albums")
    public ResponseEntity<PageResponse<AlbumDto.Response>> getAlbums(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(albumService.getAlbums(user.getId(),
                PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get album by ID")
    public ResponseEntity<AlbumDto.Response> getAlbum(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(albumService.getAlbum(id, user.getId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update album")
    public ResponseEntity<AlbumDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody AlbumDto.UpdateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(albumService.update(id, request, user.getId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete album")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        albumService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
