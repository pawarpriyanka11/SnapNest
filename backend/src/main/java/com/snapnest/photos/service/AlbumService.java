package com.snapnest.photos.service;

import com.snapnest.photos.dto.AlbumDto;
import com.snapnest.photos.dto.PageResponse;
import com.snapnest.photos.entity.Album;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.exception.ResourceNotFoundException;
import com.snapnest.photos.exception.ValidationException;
import com.snapnest.photos.mapper.AlbumMapper;
import com.snapnest.photos.repository.AlbumRepository;
import com.snapnest.photos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final AlbumMapper albumMapper;
    private final AuditService auditService;

    public AlbumDto.Response create(AlbumDto.CreateRequest request, Long userId) {
        if (albumRepository.existsByNameAndUserId(request.name(), userId)) {
            throw new ValidationException("Album with this name already exists");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Album album = Album.builder()
                .user(user)
                .name(request.name())
                .description(request.description())
                .build();
        Album saved = albumRepository.save(album);
        auditService.log(userId, "ALBUM_CREATE", "Album", saved.getId(), request.name(), null);
        return albumMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<AlbumDto.Response> getAlbums(Long userId, Pageable pageable) {
        return PageResponse.of(albumRepository.findByUserId(userId, pageable).map(albumMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public AlbumDto.Response getAlbum(Long albumId, Long userId) {
        return albumMapper.toResponse(albumRepository.findByIdAndUserId(albumId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Album", albumId)));
    }

    public AlbumDto.Response update(Long albumId, AlbumDto.UpdateRequest request, Long userId) {
        Album album = albumRepository.findByIdAndUserId(albumId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Album", albumId));
        album.setName(request.name());
        album.setDescription(request.description());
        return albumMapper.toResponse(albumRepository.save(album));
    }

    public void delete(Long albumId, Long userId) {
        Album album = albumRepository.findByIdAndUserId(albumId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Album", albumId));
        albumRepository.delete(album);
        auditService.log(userId, "ALBUM_DELETE", "Album", albumId, null, null);
    }
}
