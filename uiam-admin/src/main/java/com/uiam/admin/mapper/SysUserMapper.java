package com.uiam.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.uiam.admin.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0 LIMIT 1")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 查询用户拥有的权限码列表
     */
    @Select("""
        SELECT DISTINCT p.permission_code 
        FROM sys_user u
        LEFT JOIN sys_user_role ur ON u.id = ur.user_id
        LEFT JOIN sys_role_permission rp ON ur.role_id = rp.role_id
        LEFT JOIN sys_permission p ON rp.permission_id = p.id
        WHERE u.id = #{userId} 
          AND u.deleted = 0 
          AND u.status = 1
          AND p.deleted = 0 
          AND p.status = 1
          AND p.permission_code IS NOT NULL
        """)
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户拥有的角色编码列表
     */
    @Select("""
        SELECT DISTINCT r.role_key 
        FROM sys_user u
        LEFT JOIN sys_user_role ur ON u.id = ur.user_id
        LEFT JOIN sys_role r ON ur.role_id = r.id
        WHERE u.id = #{userId} 
          AND u.deleted = 0 
          AND u.status = 1
          AND r.deleted = 0 
          AND r.status = 1
          AND r.role_key IS NOT NULL
        """)
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);
}