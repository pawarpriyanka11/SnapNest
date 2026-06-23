package com.snapnest.photos.repository;

import com.snapnest.photos.entity.Photo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PhotoRepository extends JpaRepository<Photo, Long>, JpaSpecificationExecutor<Photo> {
    Page<Photo> findByUserId(Long userId, Pageable pageable);
    Page<Photo> findByUserIdAndAlbumId(Long userId, Long albumId, Pageable pageable);
    Page<Photo> findByUserIdAndIsFavoriteTrue(Long userId, Pageable pageable);
    Optional<Photo> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT COUNT(p) FROM Photo p WHERE p.user.id = :userId")
    long countByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM Photo p")
    long countAllPhotos();

    @Query("SELECT SUM(p.fileSize) FROM Photo p WHERE p.user.id = :userId")
    Long sumFileSizeByUserId(Long userId);
}
