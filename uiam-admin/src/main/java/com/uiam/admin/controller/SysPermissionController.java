package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysPermission;
import com.uiam.admin.mapper.SysPermissionMapper;
import com.uiam.admin.mapper.SysRolePermissionMapper;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 权限码管理接口
 */
@RestController
@RequestMapping("/system/permission")
@SaCheckLogin
public class SysPermissionController {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public SysPermissionController(SysPermissionMapper permissionMapper,
                                   SysRolePermissionMapper rolePermissionMapper) {
        this.permissionMapper = permissionMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    /**
     * 分页查询权限列表
     */
    @GetMapping("/page")
    @SaCheckPermission("system:permission:list")
    public R<Page<SysPermission>> page(PermissionPageQuery query) {
        Page<SysPermission> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getPermissionCode())) {
            wrapper.like(SysPermission::getPermissionCode, query.getPermissionCode());
        }
        if (StringUtils.hasText(query.getPermissionName())) {
            wrapper.like(SysPermission::getPermissionName, query.getPermissionName());
        }
        if (StringUtils.hasText(query.getModule())) {
            wrapper.eq(SysPermission::getModule, query.getModule());
        }
        if (query.getPermissionType() != null) {
            wrapper.eq(SysPermission::getPermissionType, query.getPermissionType());
        }
        wrapper.orderByAsc(SysPermission::getSortOrder);
        Page<SysPermission> result = permissionMapper.selectPage(page, wrapper);
        return R.ok(result);
    }

    /**
     * 查询所有权限（树形结构）
     */
    @GetMapping("/tree")
    @SaCheckPermission("system:permission:list")
    public R<List<SysPermission>> tree() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1);
        wrapper.orderByAsc(SysPermission::getSortOrder);
        List<SysPermission> all = permissionMapper.selectList(wrapper);
        return R.ok(buildTree(all));
    }

    /**
     * 查询所有权限（扁平列表，用于父级下拉选择等场景）
     */
    @GetMapping("/list")
    @SaCheckPermission("system:permission:list")
    public R<List<SysPermission>> list() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1);
        wrapper.orderByAsc(SysPermission::getSortOrder);
        return R.ok(permissionMapper.selectList(wrapper));
    }

    /**
     * 根据ID查询权限
     */
    @GetMapping("/{id}")
    @SaCheckPermission("system:permission:query")
    public R<SysPermission> getById(@PathVariable Long id) {
        return R.ok(permissionMapper.selectById(id));
    }

    /**
     * 新增权限
     */
    @PostMapping
    @SaCheckPermission("system:permission:add")
    public R<Void> add(@RequestBody SysPermission permission) {
        // 权限码唯一性校验
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        if (permissionMapper.selectCount(wrapper) > 0) {
            return R.fail("权限码已存在");
        }
        // 父级校验
        if (permission.getParentId() != null && permission.getParentId() != 0) {
            SysPermission parent = permissionMapper.selectById(permission.getParentId());
            if (parent == null) {
                return R.fail("父级权限不存在");
            }
        }
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        permission.setCreateTime(LocalDateTime.now());
        permissionMapper.insert(permission);
        return R.ok();
    }

    /**
     * 修改权限
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:permission:edit")
    public R<Void> update(@PathVariable Long id, @RequestBody SysPermission permission) {
        SysPermission exist = permissionMapper.selectById(id);
        if (exist == null) {
            return R.fail("权限不存在");
        }
        // 权限码唯一性校验（排除自身）
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        wrapper.ne(SysPermission::getId, id);
        if (permissionMapper.selectCount(wrapper) > 0) {
            return R.fail("权限码已存在");
        }
        // 不能把父级设为自己或自己的子孙
        if (permission.getParentId() != null && permission.getParentId() != 0) {
            if (permission.getParentId().equals(id)) {
                return R.fail("父级不能是自己");
            }
            SysPermission parent = permissionMapper.selectById(permission.getParentId());
            if (parent == null) {
                return R.fail("父级权限不存在");
            }
        }
        permission.setId(id);
        permission.setUpdateTime(LocalDateTime.now());
        permissionMapper.updateById(permission);
        return R.ok();
    }

    /**
     * 删除权限（有子节点或被角色引用时禁止删除）
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:permission:del")
    public R<Void> delete(@PathVariable Long id) {
        // 1. 有子节点禁止删除
        LambdaQueryWrapper<SysPermission> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(SysPermission::getParentId, id);
        if (permissionMapper.selectCount(childWrapper) > 0) {
            return R.fail("存在子权限，请先删除子权限");
        }
        // 2. 被角色引用禁止删除
        List<Long> roleIds = rolePermissionMapper.selectRoleIdsByPermissionId(id);
        if (roleIds != null && !roleIds.isEmpty()) {
            return R.fail("该权限已分配给角色，请先取消分配");
        }
        permissionMapper.deleteById(id);
        return R.ok();
    }

    /**
     * 构建权限树
     */
    private List<SysPermission> buildTree(List<SysPermission> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, SysPermission> map = list.stream()
                .collect(Collectors.toMap(SysPermission::getId, Function.identity()));
        List<SysPermission> roots = new ArrayList<>();
        for (SysPermission p : list) {
            Long parentId = p.getParentId();
            if (parentId == null || parentId == 0 || !map.containsKey(parentId)) {
                roots.add(p);
            } else {
                map.get(parentId).getChildren().add(p);
            }
        }
        return roots;
    }

    @Data
    public static class PermissionPageQuery {
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        private String permissionCode;
        private String permissionName;
        private String module;
        private Integer permissionType;
    }
}
