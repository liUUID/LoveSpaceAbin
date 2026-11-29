package com.uiam.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.uiam.admin.entity.SysUser;

import java.util.List;

/**
 * 用户Service接口
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);

    /**
     * 用户登录
     */
    SysUser login(String username, String password);

    /**
     * 查询用户拥有的权限码列表
     */
    List<String> getPermissionCodes(Long userId);

    /**
     * 查询用户拥有的角色编码列表
     */
    List<String> getRoleKeys(Long userId);
}