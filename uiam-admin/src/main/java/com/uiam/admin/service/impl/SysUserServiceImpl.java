package com.uiam.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.uiam.admin.entity.SysUser;
import com.uiam.admin.mapper.SysUserMapper;
import com.uiam.admin.service.ISysUserService;
import com.uiam.admin.service.PasswordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Service实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final PasswordService passwordService;

    public SysUserServiceImpl(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @Override
    public SysUser getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    @Override
    public SysUser login(String username, String password) {
        SysUser user = getByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        // 使用Sa-Token的BCrypt校验密码
        if (!passwordService.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);
        
        // Sa-Token登录
        StpUtil.login(user.getId());
        
        return user;
    }

    @Override
    public List<String> getPermissionCodes(Long userId) {
        return baseMapper.selectPermissionCodesByUserId(userId);
    }

    @Override
    public List<String> getRoleKeys(Long userId) {
        return baseMapper.selectRoleKeysByUserId(userId);
    }
}
