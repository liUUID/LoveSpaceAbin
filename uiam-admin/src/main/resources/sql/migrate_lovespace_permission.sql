-- =============================================================
-- LoveSpace（情侣空间）微信小程序 权限码初始化
-- 结构：目录(0) → 菜单(1) → 按钮(2)
-- 角色：lovespace_member（情侣成员，全量读写）/ lovespace_visitor（访客，只读）
-- 可重复执行（幂等）
-- =============================================================

-- -----------------------------------------------------------
-- 1. 目录节点 (type=0)
-- -----------------------------------------------------------
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace', '情侣空间', 0, 'lovespace', 0, 200, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0);

-- -----------------------------------------------------------
-- 2. 菜单节点 (type=1)
-- -----------------------------------------------------------
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:timeline', '时间线', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 210, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:timeline' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:checkin', '打卡', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 220, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:checkin' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:todo', '许愿', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 230, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:todo' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:profile', '我的', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 240, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:profile' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:remind', '提醒管理', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 250, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:remind' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:invite', '请柬', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 260, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:invite' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:milestone', '里程碑', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 270, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:milestone' AND deleted = 0);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace:couple', '空间绑定', 1, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = 'lovespace' AND deleted = 0), 280, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'lovespace:couple' AND deleted = 0);

-- -----------------------------------------------------------
-- 3. 按钮节点 (type=2)
-- -----------------------------------------------------------
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status, create_time, update_time, deleted)
SELECT v.code, v.name, 2, 'lovespace', (SELECT id FROM sys_permission WHERE permission_code = v.parent AND deleted = 0), v.sort, 1, now(), now(), 0
FROM (VALUES
    -- 时间线
    ('lovespace:timeline:list', '时间线列表', 'lovespace:timeline', 1),
    ('lovespace:timeline:add',  '时间线新增', 'lovespace:timeline', 2),
    ('lovespace:timeline:edit', '时间线编辑', 'lovespace:timeline', 3),
    ('lovespace:timeline:del',  '时间线删除', 'lovespace:timeline', 4),
    -- 打卡
    ('lovespace:checkin:list', '打卡列表', 'lovespace:checkin', 1),
    ('lovespace:checkin:add',  '打卡新增', 'lovespace:checkin', 2),
    ('lovespace:checkin:edit', '打卡编辑', 'lovespace:checkin', 3),
    ('lovespace:checkin:del',  '打卡删除', 'lovespace:checkin', 4),
    -- 许愿
    ('lovespace:todo:list',     '许愿列表', 'lovespace:todo', 1),
    ('lovespace:todo:add',      '许愿新增', 'lovespace:todo', 2),
    ('lovespace:todo:edit',     '许愿编辑', 'lovespace:todo', 3),
    ('lovespace:todo:complete', '许愿完成', 'lovespace:todo', 4),
    -- 我的
    ('lovespace:profile:list', '我的信息', 'lovespace:profile', 1),
    ('lovespace:profile:edit', '同步头像昵称', 'lovespace:profile', 2),
    -- 提醒
    ('lovespace:remind:list', '提醒列表', 'lovespace:remind', 1),
    ('lovespace:remind:add',  '提醒新增', 'lovespace:remind', 2),
    ('lovespace:remind:del',  '提醒删除', 'lovespace:remind', 3),
    -- 请柬
    ('lovespace:invite:list',   '请柬列表', 'lovespace:invite', 1),
    ('lovespace:invite:create', '请柬创建', 'lovespace:invite', 2),
    -- 里程碑
    ('lovespace:milestone:edit', '里程碑编辑', 'lovespace:milestone', 1),
    -- 空间绑定
    ('lovespace:couple:bind', '邀请绑定', 'lovespace:couple', 1)
) AS v(code, name, parent, sort)
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = v.code AND deleted = 0);

-- -----------------------------------------------------------
-- 4. 角色（sys_role）
-- -----------------------------------------------------------
INSERT INTO sys_role (role_key, role_name, description, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace_member', '情侣成员', '情侣空间两位成员，拥有全部读写权限', 200, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'lovespace_member' AND deleted = 0);

INSERT INTO sys_role (role_key, role_name, description, sort_order, status, create_time, update_time, deleted)
SELECT 'lovespace_visitor', '访客', '情侣空间访客，只读（仅列表查询）', 210, 1, now(), now(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'lovespace_visitor' AND deleted = 0);

-- -----------------------------------------------------------
-- 5. 角色-权限映射（sys_role_permission）
-- -----------------------------------------------------------
-- 情侣成员：lovespace 模块全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_key = 'lovespace_member'
  AND p.module = 'lovespace' AND p.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);

-- 访客：只读（列表查询）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_key = 'lovespace_visitor'
  AND p.deleted = 0
  AND p.permission_code IN (
      'lovespace:timeline:list',
      'lovespace:checkin:list',
      'lovespace:todo:list',
      'lovespace:profile:list',
      'lovespace:remind:list',
      'lovespace:invite:list'
  )
  AND NOT EXISTS (SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);
