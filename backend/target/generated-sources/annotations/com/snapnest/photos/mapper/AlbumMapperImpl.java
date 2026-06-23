package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.AlbumDto;
import com.snapnest.photos.entity.Album;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-23T19:21:25+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class AlbumMapperImpl implements AlbumMapper {

    @Override
    public AlbumDto.Response toResponse(Album album) {
        if ( album == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        String description = null;
        Long coverPhotoId = null;
        LocalDateTime createdAt = null;
        LocalDateTime updatedAt = null;

        id = album.getId();
        name = album.getName();
        description = album.getDescription();
        coverPhotoId = album.getCoverPhotoId();
        createdAt = album.getCreatedAt();
        updatedAt = album.getUpdatedAt();

        int photoCount = album.getPhotos().size();

        AlbumDto.Response response = new AlbumDto.Response( id, name, description, coverPhotoId, photoCount, createdAt, updatedAt );

        return response;
    }
}
