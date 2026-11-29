package com.uiam.admin.config;

import cn.dev33.satoken.stp.StpInterface;
import com.uiam.admin.service.ISysUserService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token 权限验证实现
 * 实现 StpInterface 接口，自定义权限验证逻辑
 * 
 * Sa-Token在权限校验时会自动调用此接口获取用户的权限码和角色列表
 */
@Component
public class SaTokenPermissionImpl implements StpInterface {

    private final ISysUserService userService;

    public SaTokenPermissionImpl(ISysUserService userService) {
        this.userService = userService;
    }

    /**
     * 获取用户拥有的权限码列表
     * 当使用 @SaCheckPermission("xxx") 注解时会调用此方法
     *
     * @param loginId   登录ID（根据配置可能是用户ID或其他）
     * @param loginType 登录类型
     * @return 用户拥有的权限码列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 将loginId转换为Long类型
        Long userId = Long.valueOf(loginId.toString());
        return userService.getPermissionCodes(userId);
    }

    /**
     * 获取用户拥有的角色列表
     * 当使用 @SaCheckRole("admin") 注解时会调用此方法
     *
     * @param loginId   登录ID
     * @param loginType 登录类型
     * @return 用户拥有的角色编码列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.valueOf(loginId.toString());
        return userService.getRoleKeys(userId);
    }
}