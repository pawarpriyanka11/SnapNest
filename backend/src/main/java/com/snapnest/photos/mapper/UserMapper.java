package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    AuthDto.UserResponse toUserResponse(User user);
}
