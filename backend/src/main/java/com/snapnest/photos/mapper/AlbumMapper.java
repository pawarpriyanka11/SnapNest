package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.AlbumDto;
import com.snapnest.photos.entity.Album;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    @Mapping(target = "photoCount", expression = "java(album.getPhotos().size())")
    AlbumDto.Response toResponse(Album album);
}
