package com.windsurf.auth.repository;

import com.windsurf.auth.entity.UserRole;
import com.windsurf.auth.entity.UserRole.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    Optional<UserRole> findById(UserRoleId id);

    void deleteById(UserRoleId id);

    @Query("SELECT ur FROM UserRole ur WHERE ur.id.userId = :userId AND ur.id.projectId = :projectId")
    List<UserRole> findByUserIdAndProjectId(@Param("userId") UUID userId, @Param("projectId") UUID projectId);

    @Query("SELECT DISTINCT p.action " +
           "FROM Permission p " +
           "JOIN RolePermission rp ON p.id = rp.id.permissionId " +
           "JOIN Role r ON rp.id.roleId = r.id " +
           "JOIN UserRole ur ON r.id = ur.id.roleId " +
           "WHERE ur.id.userId = :userId AND ur.id.projectId = :projectId")
    List<String> findPermissionsByUserIdAndProjectId(@Param("userId") UUID userId, @Param("projectId") UUID projectId);
}
