package com.windsurf.auth.service;

import com.windsurf.auth.entity.AuditLog;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditService {
    List<AuditLog> getAuditLogs(String projectId, LocalDateTime since);
}
