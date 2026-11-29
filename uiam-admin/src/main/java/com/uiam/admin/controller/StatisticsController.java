package com.uiam.admin.controller;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysPermission;
import com.uiam.admin.mapper.SysPermissionMapper;
import com.uiam.admin.mapper.SysRoleMapper;
import com.uiam.admin.mapper.SysUserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 系统统计接口（仅超级管理员可见）。
 */
@RestController
@RequestMapping("/system/statistics")
@SaCheckLogin
public class StatisticsController {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    public StatisticsController(SysUserMapper userMapper,
                                SysRoleMapper roleMapper,
                                SysPermissionMapper permissionMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
    }

    /**
     * 首页统计：用户数 / 角色数 / 权限码数 / 在线人数
     */
    @GetMapping
    @SaCheckRole("super_admin")
    public R<Map<String, Object>> statistics() {
        Map<String, Object> data = new HashMap<>();
        // @TableLogic 会自动加 deleted=0 条件
        data.put("userCount", userMapper.selectCount(null));
        data.put("roleCount", roleMapper.selectCount(null));
        data.put("permissionCount", permissionMapper.selectCount(null));
        data.put("onlineCount", countOnlineUsers());
        return R.ok(data);
    }

    /**
     * 统计在线人数：扫描 Sa-Token 活跃 token，按 loginId 去重。
     */
    private long countOnlineUsers() {
        try {
            List<String> keys = SaManager.getSaTokenDao()
                    .searchData("satoken:login:token:", "", 0, -1, true);
            if (keys == null || keys.isEmpty()) {
                return 0;
            }
            Set<String> loginIds = new HashSet<>();
            for (String key : keys) {
                String loginId = SaManager.getSaTokenDao().get(key);
                if (loginId != null && !loginId.isBlank()) {
                    loginIds.add(loginId);
                }
            }
            return loginIds.size();
        } catch (Exception e) {
            // DAO 不支持扫描时降级返回 0
            return 0;
        }
    }
}
