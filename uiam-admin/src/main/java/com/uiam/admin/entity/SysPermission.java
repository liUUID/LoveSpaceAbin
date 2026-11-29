package com.uiam.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限码表（权限标识）
 * 例如：oss:sys:user:del、oss:file:upload
 */
@Data
@TableName("sys_permission")
public class SysPermission implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 权限码（唯一）
     * 格式：资源:模块:实体:操作
     * 例如：oss:sys:user:del
     */
    private String permissionCode;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限类型：0-目录，1-菜单，2-按钮，3-API
     */
    private Integer permissionType;

    /**
     * 所属模块
     */
    private String module;

    /**
     * 父权限ID（用于构建树形结构）
     */
    private Long parentId;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    private Integer deleted;

    /**
     * 子权限列表（仅用于构建树形结构，不映射数据库字段）
     */
    @TableField(exist = false)
    private List<SysPermission> children = new ArrayList<>();
}