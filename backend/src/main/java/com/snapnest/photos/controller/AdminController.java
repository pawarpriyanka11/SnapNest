package com.snapnest.photos.controller;

import com.snapnest.photos.dto.AdminDto;
import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    @Operation(summary = "Get platform statistics")
    public ResponseEntity<AdminDto.PlatformStats> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public ResponseEntity<PageResponse<AuthDto.UserResponse>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getUsers(PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @PatchMapping("/users/{id}")
    @Operation(summary = "Update user details, role, or status")
    public ResponseEntity<AuthDto.UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody AdminDto.UpdateUserRequest request,
            @AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.updateUser(id, request, admin.getId()));
    }

    @PatchMapping("/users/{id}/disable")
    @Operation(summary = "Disable a user account")
    public ResponseEntity<AuthDto.UserResponse> disableUser(
            @PathVariable Long id,
            @AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.disableUser(id, admin.getId()));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete a user")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, @AuthenticationPrincipal User admin) {
        adminService.deleteUser(id, admin.getId());
        return ResponseEntity.noContent().build();
    }
}
