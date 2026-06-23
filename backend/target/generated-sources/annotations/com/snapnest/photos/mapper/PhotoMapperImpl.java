package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.PhotoDto;
import com.snapnest.photos.entity.Album;
import com.snapnest.photos.entity.Photo;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-23T19:21:25+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class PhotoMapperImpl implements PhotoMapper {

    @Override
    public PhotoDto.Response toResponse(Photo photo) {
        if ( photo == null ) {
            return null;
        }

        Long albumId = null;
        Long id = null;
        String fileName = null;
        String originalName = null;
        String contentType = null;
        Long fileSize = null;
        String fileUrl = null;
        Boolean isFavorite = null;
        LocalDateTime uploadDate = null;

        albumId = photoAlbumId( photo );
        id = photo.getId();
        fileName = photo.getFileName();
        originalName = photo.getOriginalName();
        contentType = photo.getContentType();
        fileSize = photo.getFileSize();
        fileUrl = photo.getFileUrl();
        isFavorite = photo.getIsFavorite();
        uploadDate = photo.getUploadDate();

        PhotoDto.Response response = new PhotoDto.Response( id, albumId, fileName, originalName, contentType, fileSize, fileUrl, isFavorite, uploadDate );

        return response;
    }

    private Long photoAlbumId(Photo photo) {
        if ( photo == null ) {
            return null;
        }
        Album album = photo.getAlbum();
        if ( album == null ) {
            return null;
        }
        Long id = album.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
