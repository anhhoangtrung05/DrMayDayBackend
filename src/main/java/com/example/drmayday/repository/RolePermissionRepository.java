package com.example.drmayday.repository;

import com.example.drmayday.entity.Permission;
import com.example.drmayday.entity.RolePermission;
import com.example.drmayday.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

    @Query("SELECT rp.permission FROM RolePermission rp WHERE rp.id.roleId = :roleId ORDER BY rp.id.permissionId ASC")
    List<Permission> findPermissionsByRoleId(@Param("roleId") Long roleId);

    @Query("""
            SELECT rolePermission FROM RolePermission rolePermission
            JOIN FETCH rolePermission.permission
            WHERE rolePermission.id.roleId = :roleId
            ORDER BY rolePermission.id.permissionId ASC
            """)
    List<RolePermission> findRolePermissionsWithPermissions(@Param("roleId") Long roleId);

    @Modifying
    @Query("DELETE FROM RolePermission rp WHERE rp.id.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") Long roleId);

    @Modifying
    @Query("DELETE FROM RolePermission rp WHERE rp.id.roleId = :roleId AND rp.id.permissionId = :permissionId")
    void deleteByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    boolean existsByIdRoleIdAndIdPermissionId(Long roleId, Long permissionId);

    @Query("SELECT MAX(rp.assignedAt) FROM RolePermission rp WHERE rp.id.roleId = :roleId")
    OffsetDateTime findLatestAssignedAtByRoleId(@Param("roleId") Long roleId);
}
