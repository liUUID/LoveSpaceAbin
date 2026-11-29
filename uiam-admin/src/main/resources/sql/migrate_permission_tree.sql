-- =============================================================
-- 权限树结构迁移：目录(0) → 菜单(1) → 按钮(2)
-- 将原有平铺的 28 个权限码，重构为树形层级
-- 可重复执行（幂等）
-- =============================================================

-- -----------------------------------------------------------
-- 1. 目录节点 (type=0)
-- -----------------------------------------------------------
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'system', '系统管理', 0, 'system', 0, 1, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'system' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'oss', '对象存储', 0, 'oss', 0, 100, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'oss' AND deleted = 0);

-- -----------------------------------------------------------
-- 2. 菜单节点 (type=1)
-- -----------------------------------------------------------
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'system:user', '用户管理', 1, 'system',
       (SELECT id FROM sys_permission WHERE permission_code = 'system' AND deleted = 0), 10, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'system:user' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'system:role', '角色管理', 1, 'system',
       (SELECT id FROM sys_permission WHERE permission_code = 'system' AND deleted = 0), 20, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'system:role' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'system:permission', '权限码管理', 1, 'system',
       (SELECT id FROM sys_permission WHERE permission_code = 'system' AND deleted = 0), 30, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'system:permission' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'system:client', 'SSO客户端管理', 1, 'system',
       (SELECT id FROM sys_permission WHERE permission_code = 'system' AND deleted = 0), 40, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'system:client' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'oss:file', '文件管理', 1, 'oss',
       (SELECT id FROM sys_permission WHERE permission_code = 'oss' AND deleted = 0), 110, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'oss:file' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'oss:bucket', '存储桶管理', 1, 'oss',
       (SELECT id FROM sys_permission WHERE permission_code = 'oss' AND deleted = 0), 120, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'oss:bucket' AND deleted = 0);

-- -----------------------------------------------------------
-- 3. 按钮节点 (type=2)：挂到对应菜单下，并更新为中文名
-- -----------------------------------------------------------
UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'system:user' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('system:user:list', '用户列表'),
    ('system:user:query', '用户查询'),
    ('system:user:add', '用户新增'),
    ('system:user:edit', '用户编辑'),
    ('system:user:del', '用户删除'),
    ('system:user:reset-password', '重置密码')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'system:role' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('system:role:list', '角色列表'),
    ('system:role:query', '角色查询'),
    ('system:role:add', '角色新增'),
    ('system:role:edit', '角色编辑'),
    ('system:role:del', '角色删除')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'system:permission' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('system:permission:list', '权限列表'),
    ('system:permission:query', '权限查询'),
    ('system:permission:add', '权限新增'),
    ('system:permission:edit', '权限编辑'),
    ('system:permission:del', '权限删除')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'system:client' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('system:client:list', '客户端列表'),
    ('system:client:query', '客户端查询'),
    ('system:client:add', '客户端新增'),
    ('system:client:edit', '客户端编辑'),
    ('system:client:del', '客户端删除')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'oss:file' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('oss:file:list', '文件列表'),
    ('oss:file:upload', '文件上传'),
    ('oss:file:download', '文件下载'),
    ('oss:file:delete', '文件删除')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

UPDATE sys_permission p
SET parent_id = (SELECT id FROM sys_permission WHERE permission_code = 'oss:bucket' AND deleted = 0),
    permission_type = 2, permission_name = v.new_name
FROM (VALUES
    ('oss:bucket:list', '存储桶列表'),
    ('oss:bucket:create', '存储桶创建'),
    ('oss:bucket:delete', '存储桶删除')
) AS v(code, new_name)
WHERE p.permission_code = v.code AND p.deleted = 0;

-- -----------------------------------------------------------
-- 4. 超级管理员角色重新挂载所有权限（含目录/菜单节点）
-- -----------------------------------------------------------
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_key = 'super_admin'
  AND p.deleted = 0
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_permission rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
