package com.uiam.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色-权限关联表
 */
@Data
@TableName("sys_role_permission")
public class SysRolePermission implements Serializable {

    private Long roleId;

    private Long permissionId;
}