package com.snapnest.photos.mapper;

import com.snapnest.photos.dto.AuthDto;
import com.snapnest.photos.entity.Role;
import com.snapnest.photos.entity.User;
import com.snapnest.photos.entity.UserStatus;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-23T19:21:25+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public AuthDto.UserResponse toUserResponse(User user) {
        if ( user == null ) {
            return null;
        }

        Long id = null;
        String firstName = null;
        String lastName = null;
        String email = null;
        Role role = null;
        UserStatus status = null;
        Long storageUsed = null;
        Long storageQuota = null;
        LocalDateTime createdAt = null;

        id = user.getId();
        firstName = user.getFirstName();
        lastName = user.getLastName();
        email = user.getEmail();
        role = user.getRole();
        status = user.getStatus();
        storageUsed = user.getStorageUsed();
        storageQuota = user.getStorageQuota();
        createdAt = user.getCreatedAt();

        AuthDto.UserResponse userResponse = new AuthDto.UserResponse( id, firstName, lastName, email, role, status, storageUsed, storageQuota, createdAt );

        return userResponse;
    }
}
