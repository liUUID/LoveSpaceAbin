package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysRole;
import com.uiam.admin.entity.SysUserRole;
import com.uiam.admin.mapper.SysRoleMapper;
import com.uiam.admin.mapper.SysUserRoleMapper;
import lombok.Data;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户-角色关联管理
 */
@RestController
@RequestMapping("/system/user-role")
@SaCheckLogin
public class SysUserRoleController {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    public SysUserRoleController(SysUserRoleMapper userRoleMapper, SysRoleMapper roleMapper) {
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
    }

    /**
     * 获取用户拥有的角色ID列表
     */
    @GetMapping("/list/{userId}")
    @SaCheckPermission("system:user:edit")
    public R<List<Long>> getUserRoles(@PathVariable Long userId) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        return R.ok(roleIds);
    }

    /**
     * 分配角色给用户（覆盖式）
     */
    @PutMapping("/{userId}")
    @SaCheckPermission("system:user:edit")
    @Transactional
    public R<Void> assignRoles(@PathVariable Long userId, @RequestBody RoleAssignRequest request) {
        // 删除原有关联
        userRoleMapper.deleteByUserId(userId);
        // 插入新关联
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                userRoleMapper.insert(ur);
            }
        }
        return R.ok();
    }

    @Data
    public static class RoleAssignRequest {
        private List<Long> roleIds;
    }
}