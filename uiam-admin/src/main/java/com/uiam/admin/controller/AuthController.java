package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysUser;
import com.uiam.admin.service.ISysUserService;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证相关接口
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final ISysUserService userService;

    public AuthController(ISysUserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginRequest request) {
        SysUser user = userService.login(request.getUsername(), request.getPassword());

        // 注意：Sa-Token 默认 isReadCookie=true + isLastingCookie=true，登录后会自动在响应中写入 satoken Cookie，
        // 供 SSO 重定向流程携带登录态；此处仅返回 token 值供前端保存。

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("token", StpUtil.getTokenValue());

        return R.ok(data);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @SaCheckLogin
    public R<Void> logout() {
        StpUtil.logout();
        return R.ok();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @SaCheckLogin
    public R<Map<String, Object>> getUserInfo() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        
        List<String> permissions = userService.getPermissionCodes(userId);
        List<String> roles = userService.getRoleKeys(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("permissions", permissions);
        data.put("roles", roles);
        
        return R.ok(data);
    }

    @GetMapping("/permissions")
    public R<List<String>> getPermissions(@RequestParam Long userId) {
        return R.ok(userService.getPermissionCodes(userId));
    }

    @GetMapping("/roles")
    public R<List<String>> getRoles(@RequestParam Long userId) {
        return R.ok(userService.getRoleKeys(userId));
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
