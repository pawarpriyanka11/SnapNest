package com.snapnest.photos.service;

import com.snapnest.photos.dto.SharedLinkDto;
import com.snapnest.photos.entity.Photo;
import com.snapnest.photos.entity.SharedLink;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.exception.UnauthorizedException;
import com.snapnest.photos.exception.ValidationException;
import com.snapnest.photos.repository.PhotoRepository;
import com.snapnest.photos.repository.SharedLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SharedLinkService {

    private final SharedLinkRepository sharedLinkRepository;
    private final PhotoRepository photoRepository;
    private final S3Service s3Service;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public SharedLinkDto.Response create(SharedLinkDto.CreateRequest request, Long userId) {
        Photo photo = photoRepository.findByIdAndUserId(request.photoId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", request.photoId()));
        SharedLink link = SharedLink.builder()
                .photo(photo)
                .token(UUID.randomUUID().toString())
                .expiryDate(request.expiryDate())
                .build();
        return toResponse(sharedLinkRepository.save(link));
    }

    @Transactional(readOnly = true)
    public List<SharedLinkDto.Response> getMyLinks(Long userId) {
        return sharedLinkRepository.findByPhotoUserIdAndIsActiveTrue(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public String resolveSharedPhoto(String token) {
        SharedLink link = sharedLinkRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Shared link not found"));
        if (!link.getIsActive() || link.isExpired()) {
            throw new ValidationException("This link has expired or been revoked");
        }
        return s3Service.generatePresignedUrl(link.getPhoto().getS3Key());
    }

    public void revoke(Long linkId, Long userId) {
        SharedLink link = sharedLinkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("SharedLink", linkId));
        if (!link.getPhoto().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Not authorized to revoke this link");
        }
        link.setIsActive(false);
        sharedLinkRepository.save(link);
    }

    private SharedLinkDto.Response toResponse(SharedLink link) {
        return new SharedLinkDto.Response(
                link.getId(),
                link.getPhoto().getId(),
                link.getToken(),
                frontendUrl + "/shared/" + link.getToken(),
                link.getExpiryDate(),
                link.getIsActive(),
                link.getCreatedAt()
        );
    }
}
