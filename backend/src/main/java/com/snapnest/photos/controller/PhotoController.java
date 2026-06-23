package com.snapnest.photos.controller;

import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.dto.PhotoDto;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.service.PhotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/photos")
@RequiredArgsConstructor
@Tag(name = "Photos")
public class PhotoController {

    private final PhotoService photoService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a photo or video")
    public ResponseEntity<PhotoDto.Response> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long albumId,
            @AuthenticationPrincipal User user) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(photoService.upload(file, albumId, user.getId()));
    }

    @GetMapping
    @Operation(summary = "Get all photos for current user")
    public ResponseEntity<PageResponse<PhotoDto.Response>> getPhotos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.getPhotos(user.getId(),
                PageRequest.of(page, size, Sort.by("uploadDate").descending())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single photo by ID")
    public ResponseEntity<PhotoDto.Response> getPhoto(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.getPhoto(id, user.getId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a photo")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        photoService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/favorite")
    @Operation(summary = "Toggle favorite status")
    public ResponseEntity<PhotoDto.Response> toggleFavorite(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.toggleFavorite(id, user.getId()));
    }

    @PatchMapping("/{id}/move")
    @Operation(summary = "Move photo to album")
    public ResponseEntity<PhotoDto.Response> move(
            @PathVariable Long id,
            @RequestBody PhotoDto.MoveRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.moveToAlbum(id, user.getId(), request));
    }

    @GetMapping("/search")
    @Operation(summary = "Search photos by filename, date, or album")
    public ResponseEntity<PageResponse<PhotoDto.Response>> search(
            @RequestParam(required = false) String filename,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long albumId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.search(user.getId(), filename, date, albumId,
                PageRequest.of(page, size, Sort.by("uploadDate").descending())));
    }

    @GetMapping("/favorites")
    @Operation(summary = "Get favorite photos")
    public ResponseEntity<PageResponse<PhotoDto.Response>> getFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(photoService.getFavorites(user.getId(),
                PageRequest.of(page, size, Sort.by("uploadDate").descending())));
    }
}
