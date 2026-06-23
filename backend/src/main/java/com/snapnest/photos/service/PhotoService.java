package com.snapnest.photos.service;

import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.dto.PhotoDto;
import com.snapnest.photos.entity.Album;
import com.snapnest.photos.entity.Photo;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.exception.StorageException;
import com.snapnest.photos.exception.ValidationException;
import com.snapnest.photos.mapper.PhotoMapper;
import com.snapnest.photos.repository.AlbumRepository;
import com.snapnest.photos.repository.PhotoRepository;
import com.snapnest.photos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final S3Service s3Service;
    private final PhotoMapper photoMapper;
    private final AuditService auditService;

    @Value("${app.upload.max-file-size}")
    private long maxFileSize;

    @Value("${app.upload.allowed-types}")
    private String allowedTypes;

    public PhotoDto.Response upload(MultipartFile file, Long albumId, Long userId) throws IOException {
        validateFile(file);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        checkStorageQuota(user, file.getSize());

        String s3Key = s3Service.uploadFile(file, userId);
        String fileUrl = s3Service.generatePresignedUrl(s3Key);

        Photo photo = Photo.builder()
                .user(user)
                .fileName(s3Key.substring(s3Key.lastIndexOf('/') + 1))
                .originalName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .s3Key(s3Key)
                .fileUrl(fileUrl)
                .build();

        if (albumId != null) {
            Album album = albumRepository.findByIdAndUserId(albumId, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Album", albumId));
            photo.setAlbum(album);
        }

        photoRepository.save(photo);
        user.setStorageUsed(user.getStorageUsed() + file.getSize());
        userRepository.save(user);
        auditService.log(userId, "PHOTO_UPLOAD", "Photo", photo.getId(), file.getOriginalFilename(), null);
        return photoMapper.toResponse(photo);
    }

    @Transactional(readOnly = true)
    public PageResponse<PhotoDto.Response> getPhotos(Long userId, Pageable pageable) {
        return PageResponse.of(photoRepository.findByUserId(userId, pageable).map(photoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PhotoDto.Response getPhoto(Long photoId, Long userId) {
        Photo photo = photoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));
        photo.setFileUrl(s3Service.generatePresignedUrl(photo.getS3Key()));
        return photoMapper.toResponse(photo);
    }

    public void delete(Long photoId, Long userId) {
        Photo photo = photoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));
        s3Service.deleteFile(photo.getS3Key());
        User user = photo.getUser();
        user.setStorageUsed(Math.max(0, user.getStorageUsed() - photo.getFileSize()));
        userRepository.save(user);
        photoRepository.delete(photo);
        auditService.log(userId, "PHOTO_DELETE", "Photo", photoId, null, null);
    }

    public PhotoDto.Response toggleFavorite(Long photoId, Long userId) {
        Photo photo = photoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));
        photo.setIsFavorite(!photo.getIsFavorite());
        return photoMapper.toResponse(photoRepository.save(photo));
    }

    public PhotoDto.Response moveToAlbum(Long photoId, Long userId, PhotoDto.MoveRequest request) {
        Photo photo = photoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));
        if (request.albumId() == null) {
            photo.setAlbum(null);
        } else {
            Album album = albumRepository.findByIdAndUserId(request.albumId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Album", request.albumId()));
            photo.setAlbum(album);
        }
        return photoMapper.toResponse(photoRepository.save(photo));
    }

    @Transactional(readOnly = true)
    public PageResponse<PhotoDto.Response> search(Long userId, String filename, LocalDate date, Long albumId, Pageable pageable) {
        Specification<Photo> spec = Specification.where(
                (root, query, cb) -> cb.equal(root.get("user").get("id"), userId));
        if (filename != null && !filename.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("originalName")), "%" + filename.toLowerCase() + "%"));
        }
        if (date != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.function("DATE", LocalDate.class, root.get("uploadDate")), date));
        }
        if (albumId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("album").get("id"), albumId));
        }
        return PageResponse.of(photoRepository.findAll(spec, pageable).map(photoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<PhotoDto.Response> getFavorites(Long userId, Pageable pageable) {
        return PageResponse.of(photoRepository.findByUserIdAndIsFavoriteTrue(userId, pageable).map(photoMapper::toResponse));
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) throw new ValidationException("File is empty");
        if (file.getSize() > maxFileSize) throw new StorageException("File exceeds maximum size of " + maxFileSize / 1024 / 1024 + "MB");
        List<String> allowed = Arrays.asList(allowedTypes.split(","));
        if (!allowed.contains(file.getContentType())) {
            throw new ValidationException("File type not allowed: " + file.getContentType());
        }
    }

    private void checkStorageQuota(User user, long fileSize) {
        if (user.getStorageUsed() + fileSize > user.getStorageQuota()) {
            throw new StorageException("Storage quota exceeded");
        }
    }
}
