package com.snapnest.photos.validation;

import com.snapnest.photos.exception.StorageException;
import com.snapnest.photos.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Component
public class FileValidator {

    @Value("${app.upload.max-file-size}")
    private long maxFileSize;

    @Value("${app.upload.allowed-types}")
    private String allowedTypes;

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("File must not be empty");
        }
        if (file.getSize() > maxFileSize) {
            throw new StorageException("File size exceeds the maximum allowed limit of "
                    + maxFileSize / 1024 / 1024 + " MB");
        }
        List<String> allowed = Arrays.asList(allowedTypes.split(","));
        if (!allowed.contains(file.getContentType())) {
            throw new ValidationException("File type not allowed: " + file.getContentType()
                    + ". Allowed types: " + allowedTypes);
        }
    }
}
