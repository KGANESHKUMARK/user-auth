package com.windsurf.auth.controller;

import com.windsurf.auth.entity.AuditLog;
import com.windsurf.auth.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Audit log viewing APIs")
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/logs")
    @Operation(summary = "List audit logs", description = "List all audit logs, optionally filtered by project or since a timestamp")
    @PreAuthorize("hasPermission('SYSTEM', 'READ') or hasPermission('PROJECT', 'READ')")
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) @Parameter(description = "ISO datetime, e.g. 2025-01-01T00:00:00")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        List<AuditLog> logs = auditService.getAuditLogs(projectId, since);
        return ResponseEntity.ok(logs);
    }
}
