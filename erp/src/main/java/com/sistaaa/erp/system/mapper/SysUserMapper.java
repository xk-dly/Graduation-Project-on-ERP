package com.sistaaa.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND is_deleted = 0 LIMIT 1")
    SysUser selectByUsername(@Param("username") String username);

    @Select("""
            SELECT DISTINCT p.permission_code
            FROM sys_permission p
            JOIN (
                SELECT rp.permission_id
                FROM sys_role_permission rp
                JOIN sys_user_role ur ON ur.role_id = rp.role_id
                JOIN sys_role r ON r.id = ur.role_id AND r.status = 1 AND r.is_deleted = 0
                WHERE ur.user_id = #{userId}
                UNION
                SELECT up.permission_id
                FROM sys_user_permission up
                WHERE up.user_id = #{userId} AND up.effect = 1
                  AND (up.expires_at IS NULL OR up.expires_at > NOW())
            ) x ON x.permission_id = p.id
            WHERE p.status = 1 AND p.is_deleted = 0
              AND p.id NOT IN (
                  SELECT permission_id FROM sys_user_permission
                  WHERE user_id = #{userId} AND effect = 2
                    AND (expires_at IS NULL OR expires_at > NOW())
              )
            """)
    List<String> selectPermissionCodes(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT p.*
            FROM sys_permission p
            JOIN (
                SELECT rp.permission_id
                FROM sys_role_permission rp
                JOIN sys_user_role ur ON ur.role_id = rp.role_id
                JOIN sys_role r ON r.id = ur.role_id AND r.status = 1 AND r.is_deleted = 0
                WHERE ur.user_id = #{userId}
                UNION
                SELECT up.permission_id
                FROM sys_user_permission up
                WHERE up.user_id = #{userId} AND up.effect = 1
                  AND (up.expires_at IS NULL OR up.expires_at > NOW())
            ) x ON x.permission_id = p.id
            WHERE p.status = 1 AND p.is_deleted = 0 AND p.permission_type IN (1, 2)
              AND p.id NOT IN (
                  SELECT permission_id FROM sys_user_permission
                  WHERE user_id = #{userId} AND effect = 2
                    AND (expires_at IS NULL OR expires_at > NOW())
              )
            ORDER BY p.sort_order, p.id
            """)
    List<SysPermission> selectMenusByUserId(@Param("userId") Long userId);

    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT permission_id FROM sys_user_permission
            WHERE user_id = #{userId} AND effect = 1
              AND (expires_at IS NULL OR expires_at > NOW())
            """)
    List<Long> selectGrantedPermissionIds(@Param("userId") Long userId);

    @Select("""
            SELECT permission_id FROM sys_user_permission
            WHERE user_id = #{userId} AND effect = 2
              AND (expires_at IS NULL OR expires_at > NOW())
            """)
    List<Long> selectDeniedPermissionIds(@Param("userId") Long userId);
}
