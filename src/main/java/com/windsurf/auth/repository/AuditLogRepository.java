package com.windsurf.auth.repository;

import com.windsurf.auth.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    @Query("SELECT a FROM AuditLog a WHERE (:projectId IS NULL OR a.project.id = :projectId) ORDER BY a.createdAt DESC")
    List<AuditLog> findByProjectIdOrderByCreatedAtDesc(@Param("projectId") String projectId);

    @Query("SELECT a FROM AuditLog a WHERE a.actor.id = :actorId ORDER BY a.createdAt DESC")
    List<AuditLog> findByActorIdOrderByCreatedAtDesc(@Param("actorId") String actorId);

    @Query("SELECT a FROM AuditLog a WHERE a.createdAt >= :since ORDER BY a.createdAt DESC")
    List<AuditLog> findByCreatedAtAfterOrderByCreatedAtDesc(@Param("since") LocalDateTime since);
}
