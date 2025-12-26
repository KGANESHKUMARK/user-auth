package com.windsurf.auth.service.impl;

import com.windsurf.auth.entity.AuditLog;
import com.windsurf.auth.repository.AuditLogRepository;
import com.windsurf.auth.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public List<AuditLog> getAuditLogs(String projectId, LocalDateTime since) {
        if (since != null) {
            return auditLogRepository.findByCreatedAtAfterOrderByCreatedAtDesc(since);
        }
        if (projectId != null && !projectId.isBlank()) {
            return auditLogRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        }
        return auditLogRepository.findAll();
    }
}
