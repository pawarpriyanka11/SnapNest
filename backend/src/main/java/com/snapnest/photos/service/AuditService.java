package com.snapnest.photos.service;

import com.snapnest.photos.entity.AuditLog;
import com.snapnest.photos.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void log(Long userId, String action, String entityType, Long entityId, String details, String ipAddress) {
        auditLogRepository.save(AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .build());
    }

    @Async
    public void log(Long userId, String action) {
        log(userId, action, null, null, null, null);
    }
}
