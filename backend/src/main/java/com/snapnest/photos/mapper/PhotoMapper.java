package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.PhotoDto;
import com.snapnest.photos.entity.Photo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PhotoMapper {

    @Mapping(target = "albumId", source = "album.id")
    PhotoDto.Response toResponse(Photo photo);
}
