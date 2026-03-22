package com.reqwriteai.audit;

import com.reqwriteai.entity.AuditLog;
import com.reqwriteai.entity.User;
import com.reqwriteai.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void log(User user, String action, String resourceType,
            UUID resourceId, Map<String, Object> details) {
        try {
            AuditLog entry = AuditLog.builder()
                    .user(user)
                    .action(action)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .details(details)
                    .build();
            auditLogRepository.save(entry);
        } catch (Exception e) {
            // Audit log hatası ana akışı engellemez
            log.error("Audit log kaydedilemedi — action: {}, hata: {}", action, e.getMessage());
        }
    }
}
