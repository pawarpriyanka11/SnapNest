package com.snapnest.photos.repository;

import com.snapnest.photos.entity.SharedLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SharedLinkRepository extends JpaRepository<SharedLink, Long> {
    Optional<SharedLink> findByToken(String token);
    List<SharedLink> findByPhotoId(Long photoId);
    List<SharedLink> findByPhotoUserIdAndIsActiveTrue(Long userId);
}
