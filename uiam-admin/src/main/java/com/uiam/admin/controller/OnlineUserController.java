package com.uiam.admin.controller;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.sso.processor.SaSsoServerProcessor;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysUser;
import com.uiam.admin.mapper.SysUserMapper;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 在线用户管理接口（仅超级管理员可见）。
 *
 * <p>通过扫描 Sa-Token 活跃 token 统计在线用户，并支持强制下线（踢下线）。</p>
 */
@RestController
@RequestMapping("/system/online")
@SaCheckLogin
public class OnlineUserController {

    private final SysUserMapper userMapper;

    public OnlineUserController(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 在线用户列表（含每个账号的活跃会话数）
     */
    @GetMapping("/list")
    @SaCheckRole("super_admin")
    public R<List<Map<String, Object>>> list() {
        // 扫描活跃 token，按 loginId 统计会话数
        Map<Long, Integer> deviceCounts = new HashMap<>();
        try {
            List<String> keys = SaManager.getSaTokenDao()
                    .searchData("satoken:login:token:", "", 0, -1, true);
            if (keys != null) {
                for (String key : keys) {
                    String loginId = SaManager.getSaTokenDao().get(key);
                    if (loginId != null && !loginId.isBlank()) {
                        try {
                            deviceCounts.merge(Long.valueOf(loginId), 1, Integer::sum);
                        } catch (NumberFormatException ignored) {
                            // 非法 loginId 跳过
                        }
                    }
                }
            }
        } catch (Exception e) {
            // DAO 不支持扫描时返回空列表
            return R.ok(new ArrayList<>());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : deviceCounts.entrySet()) {
            SysUser user = userMapper.selectById(e.getKey());
            if (user == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getId());
            item.put("username", user.getUsername());
            item.put("nickname", user.getNickname());
            item.put("deviceCount", e.getValue());
            item.put("lastLoginTime", user.getLastLoginTime());
            result.add(item);
        }
        return R.ok(result);
    }

    /**
     * 强制下线指定账号（单点登出：踢服务端会话 + 广播所有接入客户端下线）
     */
    @DeleteMapping("/{userId}")
    @SaCheckRole("super_admin")
    public R<Void> kick(@PathVariable Long userId) {
        // 使用 SSO 单点注销：内部会 ① 推送登出消息给所有客户端 ② 通知注册了 logoutCall 的客户端 ③ 踢服务端自身会话
        SaSsoServerProcessor.instance.ssoServerTemplate.ssoLogout(userId);
        return R.ok();
    }
}
