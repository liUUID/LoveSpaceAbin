package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysRolePermission;
import com.uiam.admin.mapper.SysPermissionMapper;
import com.uiam.admin.mapper.SysRolePermissionMapper;
import lombok.Data;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色-权限关联管理
 */
@RestController
@RequestMapping("/system/role-permission")
@SaCheckLogin
public class SysRolePermissionController {

    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;

    public SysRolePermissionController(SysRolePermissionMapper rolePermissionMapper,
                                        SysPermissionMapper permissionMapper) {
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
    }

    /**
     * 获取角色拥有的权限ID列表
     */
    @GetMapping("/list/{roleId}")
    @SaCheckPermission("system:role:edit")
    public R<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
        return R.ok(permissionIds);
    }

    /**
     * 分配权限给角色（覆盖式）
     */
    @PutMapping("/{roleId}")
    @SaCheckPermission("system:role:edit")
    @Transactional
    public R<Void> assignPermissions(@PathVariable Long roleId, @RequestBody PermissionAssignRequest request) {
        // 删除原有关联
        rolePermissionMapper.deleteByRoleId(roleId);
        // 插入新关联
        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
            for (Long permissionId : request.getPermissionIds()) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(permissionId);
                rolePermissionMapper.insert(rp);
            }
        }
        return R.ok();
    }

    @Data
    public static class PermissionAssignRequest {
        private List<Long> permissionIds;
    }
}
