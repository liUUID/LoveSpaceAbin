package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysRole;
import com.uiam.admin.service.ISysUserService;
import com.uiam.admin.mapper.SysRoleMapper;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色管理接口
 */
@RestController
@RequestMapping("/system/role")
@SaCheckLogin
public class SysRoleController {

    private final SysRoleMapper roleMapper;

    public SysRoleController(SysRoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    /**
     * 分页查询角色列表
     */
    @GetMapping("/page")
    @SaCheckPermission("system:role:list")
    public R<Page<SysRole>> page(RolePageQuery query) {
        Page<SysRole> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getRoleName())) {
            wrapper.like(SysRole::getRoleName, query.getRoleName());
        }
        if (StringUtils.hasText(query.getRoleKey())) {
            wrapper.like(SysRole::getRoleKey, query.getRoleKey());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysRole::getStatus, query.getStatus());
        }
        wrapper.orderByAsc(SysRole::getSortOrder);
        Page<SysRole> result = roleMapper.selectPage(page, wrapper);
        return R.ok(result);
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/list")
    @SaCheckPermission("system:role:list")
    public R<List<SysRole>> list() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1);
        wrapper.orderByAsc(SysRole::getSortOrder);
        return R.ok(roleMapper.selectList(wrapper));
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    @SaCheckPermission("system:role:query")
    public R<SysRole> getById(@PathVariable Long id) {
        return R.ok(roleMapper.selectById(id));
    }

    /**
     * 新增角色
     */
    @PostMapping
    @SaCheckPermission("system:role:add")
    public R<Void> add(@RequestBody SysRole role) {
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        roleMapper.insert(role);
        return R.ok();
    }

    /**
     * 修改角色
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:role:edit")
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.updateById(role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:role:del")
    public R<Void> delete(@PathVariable Long id) {
        roleMapper.deleteById(id);
        return R.ok();
    }

    @Data
    public static class RolePageQuery {
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        private String roleName;
        private String roleKey;
        private Integer status;
    }
}
