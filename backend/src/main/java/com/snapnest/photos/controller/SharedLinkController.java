package com.snapnest.photos.controller;

import com.snapnest.photos.dto.SharedLinkDto;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.service.SharedLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Sharing")
public class SharedLinkController {

    private final SharedLinkService sharedLinkService;

    @PostMapping("/share")
    @Operation(summary = "Create a shareable link")
    public ResponseEntity<SharedLinkDto.Response> create(
            @RequestBody SharedLinkDto.CreateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sharedLinkService.create(request, user.getId()));
    }

    @GetMapping("/share")
    @Operation(summary = "Get all my shared links")
    public ResponseEntity<List<SharedLinkDto.Response>> getMyLinks(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(sharedLinkService.getMyLinks(user.getId()));
    }

    @DeleteMapping("/share/{id}")
    @Operation(summary = "Revoke a shared link")
    public ResponseEntity<Void> revoke(@PathVariable Long id, @AuthenticationPrincipal User user) {
        sharedLinkService.revoke(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/shared/{token}")
    @Operation(summary = "Access a shared photo (public)")
    public ResponseEntity<String> accessShared(@PathVariable String token) {
        return ResponseEntity.ok(sharedLinkService.resolveSharedPhoto(token));
    }
}
