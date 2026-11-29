package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysUser;
import com.uiam.admin.service.ISysUserService;
import com.uiam.admin.service.PasswordService;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 用户管理接口
 */
@RestController
@RequestMapping("/system/user")
@SaCheckLogin
public class SysUserController {

    private final ISysUserService userService;
    private final PasswordService passwordService;

    public SysUserController(ISysUserService userService, PasswordService passwordService) {
        this.userService = userService;
        this.passwordService = passwordService;
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    @SaCheckPermission("system:user:list")
    public R<Page<SysUser>> page(UserPageQuery query) {
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(SysUser::getUsername, query.getUsername());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = userService.page(page, wrapper);
        // 脱敏：不返回密码
        result.getRecords().forEach(u -> u.setPassword(null));
        return R.ok(result);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    @SaCheckPermission("system:user:query")
    public R<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        user.setPassword(null);
        return R.ok(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @SaCheckPermission("system:user:add")
    public R<Void> add(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        SysUser exist = userService.getByUsername(user.getUsername());
        if (exist != null) {
            return R.fail("用户名已存在");
        }
        // 使用Sa-Token的BCrypt加密密码
        user.setPassword(passwordService.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userService.save(user);
        return R.ok();
    }

    /**
     * 修改用户
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:user:edit")
    public R<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        user.setPassword(null); // 不允许通过此接口修改密码
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:user:del")
    public R<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return R.ok();
    }

    /**
     * 重置密码
     */
    @PutMapping("/{id}/reset-password")
    @SaCheckPermission("system:user:reset-password")
    public R<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        SysUser user = new SysUser();
        user.setId(id);
        // 使用Sa-Token的BCrypt加密密码
        user.setPassword(passwordService.encode(password));
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        return R.ok();
    }

    @Data
    public static class UserPageQuery {
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        private String username;
        private Integer status;
    }
}
