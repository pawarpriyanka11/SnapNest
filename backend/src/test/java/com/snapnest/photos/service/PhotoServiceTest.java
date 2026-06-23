package com.snapnest.photos.service;

import com.snapnest.photos.entity.Photo;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.exception.StorageException;
import com.snapnest.photos.mapper.PhotoMapper;
import com.snapnest.photos.repository.AlbumRepository;
import com.snapnest.photos.repository.PhotoRepository;
import com.snapnest.photos.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    @Mock PhotoRepository photoRepository;
    @Mock UserRepository userRepository;
    @Mock AlbumRepository albumRepository;
    @Mock S3Service s3Service;
    @Mock PhotoMapper photoMapper;
    @Mock AuditService auditService;

    @InjectMocks PhotoService photoService;

    @Test
    void upload_shouldThrow_whenFileTypeNotAllowed() {
        ReflectionTestUtils.setField(photoService, "maxFileSize", 52428800L);
        ReflectionTestUtils.setField(photoService, "allowedTypes", "image/jpeg,image/png");

        MockMultipartFile file = new MockMultipartFile("file", "test.exe",
                "application/octet-stream", new byte[100]);

        User user = User.builder().id(1L).storageUsed(0L).storageQuota(5368709120L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> photoService.upload(file, null, 1L))
                .isInstanceOf(Exception.class);
    }

    @Test
    void delete_shouldThrow_whenPhotoNotFound() {
        when(photoRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> photoService.delete(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void toggleFavorite_shouldFlipFavoriteStatus() {
        Photo photo = Photo.builder().id(1L).isFavorite(false).build();
        when(photoRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(photo));
        when(photoRepository.save(any())).thenReturn(photo);
        when(photoMapper.toResponse(any())).thenReturn(null);

        photoService.toggleFavorite(1L, 1L);

        assertThat(photo.getIsFavorite()).isTrue();
    }
}
