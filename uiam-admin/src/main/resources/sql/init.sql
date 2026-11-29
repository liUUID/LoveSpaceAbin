-- UIAM database initialization for PostgreSQL 15+
-- This script is idempotent and can run against a fresh database or an older UIAM schema.

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100) DEFAULT '',
    email VARCHAR(100) DEFAULT '',
    phone VARCHAR(20) DEFAULT '',
    avatar VARCHAR(500) DEFAULT '',
    status SMALLINT DEFAULT 1,
    last_login_time TIMESTAMP DEFAULT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS username VARCHAR(50);
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS password VARCHAR(255);
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS nickname VARCHAR(100) DEFAULT '';
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS email VARCHAR(100) DEFAULT '';
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS phone VARCHAR(20) DEFAULT '';
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS avatar VARCHAR(500) DEFAULT '';
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS status SMALLINT DEFAULT 1;
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS last_login_time TIMESTAMP DEFAULT NULL;
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS deleted SMALLINT DEFAULT 0;
CREATE SEQUENCE IF NOT EXISTS sys_user_id_seq;
SELECT setval('sys_user_id_seq', COALESCE((SELECT MAX(id) FROM sys_user), 0) + 1, false);
ALTER TABLE sys_user ALTER COLUMN id SET DEFAULT nextval('sys_user_id_seq');

COMMENT ON TABLE sys_user IS 'System users';
CREATE INDEX IF NOT EXISTS idx_sys_user_username ON sys_user(username);
CREATE INDEX IF NOT EXISTS idx_sys_user_status ON sys_user(status);
CREATE INDEX IF NOT EXISTS idx_sys_user_deleted ON sys_user(deleted);

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGSERIAL PRIMARY KEY,
    role_key VARCHAR(100) NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    description VARCHAR(500) DEFAULT '',
    sort_order INT DEFAULT 0,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS role_key VARCHAR(100);
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS role_name VARCHAR(100);
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS description VARCHAR(500) DEFAULT '';
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0;
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS status SMALLINT DEFAULT 1;
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS deleted SMALLINT DEFAULT 0;
CREATE SEQUENCE IF NOT EXISTS sys_role_id_seq;
SELECT setval('sys_role_id_seq', COALESCE((SELECT MAX(id) FROM sys_role), 0) + 1, false);
ALTER TABLE sys_role ALTER COLUMN id SET DEFAULT nextval('sys_role_id_seq');

COMMENT ON TABLE sys_role IS 'System roles';
CREATE INDEX IF NOT EXISTS idx_sys_role_role_key ON sys_role(role_key);
CREATE INDEX IF NOT EXISTS idx_sys_role_status ON sys_role(status);
CREATE INDEX IF NOT EXISTS idx_sys_role_deleted ON sys_role(deleted);

CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGSERIAL PRIMARY KEY,
    permission_code VARCHAR(200) NOT NULL,
    permission_name VARCHAR(100) NOT NULL,
    permission_type SMALLINT DEFAULT 2,
    module VARCHAR(50) DEFAULT '',
    parent_id BIGINT DEFAULT 0,
    sort_order INT DEFAULT 0,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS permission_code VARCHAR(200);
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS permission_name VARCHAR(100);
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS permission_type SMALLINT DEFAULT 2;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS module VARCHAR(50) DEFAULT '';
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS parent_id BIGINT DEFAULT 0;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS status SMALLINT DEFAULT 1;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS deleted SMALLINT DEFAULT 0;
CREATE SEQUENCE IF NOT EXISTS sys_permission_id_seq;
SELECT setval('sys_permission_id_seq', COALESCE((SELECT MAX(id) FROM sys_permission), 0) + 1, false);
ALTER TABLE sys_permission ALTER COLUMN id SET DEFAULT nextval('sys_permission_id_seq');

COMMENT ON TABLE sys_permission IS 'Permission codes';
CREATE INDEX IF NOT EXISTS idx_sys_permission_code ON sys_permission(permission_code);
CREATE INDEX IF NOT EXISTS idx_sys_permission_type ON sys_permission(permission_type);
CREATE INDEX IF NOT EXISTS idx_sys_permission_module ON sys_permission(module);
CREATE INDEX IF NOT EXISTS idx_sys_permission_deleted ON sys_permission(deleted);

CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);

COMMENT ON TABLE sys_user_role IS 'User role relations';
CREATE INDEX IF NOT EXISTS idx_sys_user_role_user ON sys_user_role(user_id);
CREATE INDEX IF NOT EXISTS idx_sys_user_role_role ON sys_user_role(role_id);

CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
);

COMMENT ON TABLE sys_role_permission IS 'Role permission relations';
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_role ON sys_role_permission(role_id);
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_perm ON sys_role_permission(permission_id);

CREATE TABLE IF NOT EXISTS sys_sso_client (
    id BIGSERIAL PRIMARY KEY,
    client_id VARCHAR(100) NOT NULL,
    client_name VARCHAR(100) NOT NULL,
    client_secret VARCHAR(255) NOT NULL,
    redirect_uri VARCHAR(500) NOT NULL,
    is_enabled SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS client_id VARCHAR(100);
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS client_name VARCHAR(100);
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS client_secret VARCHAR(255);
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS redirect_uri VARCHAR(500);
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS is_enabled SMALLINT DEFAULT 1;
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_sso_client ADD COLUMN IF NOT EXISTS deleted SMALLINT DEFAULT 0;
CREATE SEQUENCE IF NOT EXISTS sys_sso_client_id_seq;
SELECT setval('sys_sso_client_id_seq', COALESCE((SELECT MAX(id) FROM sys_sso_client), 0) + 1, false);
ALTER TABLE sys_sso_client ALTER COLUMN id SET DEFAULT nextval('sys_sso_client_id_seq');

COMMENT ON TABLE sys_sso_client IS 'Registered SSO clients';
CREATE INDEX IF NOT EXISTS idx_sys_sso_client_id ON sys_sso_client(client_id);

INSERT INTO sys_user (username, password, nickname, status)
SELECT 'admin',
       '$2a$10$6Ky8E50xplLMJIZNCid8OO9sobH8Yf53Fx3H6la/ST5PvSuNVXT1C',
       'Administrator',
       1
WHERE NOT EXISTS (
    SELECT 1 FROM sys_user WHERE username = 'admin' AND COALESCE(deleted, 0) = 0
);

INSERT INTO sys_role (role_key, role_name, description, sort_order, status)
SELECT v.role_key, v.role_name, v.description, v.sort_order, v.status
FROM (VALUES
    ('super_admin', 'Super Administrator', 'All permissions', 1, 1),
    ('user', 'User', 'Normal user', 2, 1)
) AS v(role_key, role_name, description, sort_order, status)
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role r WHERE r.role_key = v.role_key AND COALESCE(r.deleted, 0) = 0
);

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'admin'
  AND r.role_key = 'super_admin'
  AND NOT EXISTS (
      SELECT 1 FROM sys_user_role ur WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

-- 权限树：目录(0) → 菜单(1) → 按钮(2)

-- 目录节点
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status)
SELECT v.code, v.name, 0, v.module, 0, v.sort, 1
FROM (VALUES
    ('system', '系统管理', 'system', 1),
    ('oss', '对象存储', 'oss', 100)
) AS v(code, name, module, sort)
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission p
    WHERE p.permission_code = v.code AND COALESCE(p.deleted, 0) = 0
);

-- 菜单节点
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status)
SELECT v.code, v.name, 1, v.module,
       (SELECT id FROM sys_permission WHERE permission_code = v.parent_code AND COALESCE(deleted, 0) = 0),
       v.sort, 1
FROM (VALUES
    ('system:user', '用户管理', 'system', 'system', 10),
    ('system:role', '角色管理', 'system', 'system', 20),
    ('system:permission', '权限码管理', 'system', 'system', 30),
    ('system:client', 'SSO客户端管理', 'system', 'system', 40),
    ('oss:file', '文件管理', 'oss', 'oss', 110),
    ('oss:bucket', '存储桶管理', 'oss', 'oss', 120)
) AS v(code, name, module, parent_code, sort)
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission p
    WHERE p.permission_code = v.code AND COALESCE(p.deleted, 0) = 0
);

-- 按钮节点
INSERT INTO sys_permission (permission_code, permission_name, permission_type, module, parent_id, sort_order, status)
SELECT v.code, v.name, 2, v.module,
       (SELECT id FROM sys_permission WHERE permission_code = v.parent_code AND COALESCE(deleted, 0) = 0),
       v.sort, 1
FROM (VALUES
    ('system:user:list', '用户列表', 'system', 'system:user', 11),
    ('system:user:query', '用户查询', 'system', 'system:user', 12),
    ('system:user:add', '用户新增', 'system', 'system:user', 13),
    ('system:user:edit', '用户编辑', 'system', 'system:user', 14),
    ('system:user:del', '用户删除', 'system', 'system:user', 15),
    ('system:user:reset-password', '重置密码', 'system', 'system:user', 16),
    ('system:role:list', '角色列表', 'system', 'system:role', 21),
    ('system:role:query', '角色查询', 'system', 'system:role', 22),
    ('system:role:add', '角色新增', 'system', 'system:role', 23),
    ('system:role:edit', '角色编辑', 'system', 'system:role', 24),
    ('system:role:del', '角色删除', 'system', 'system:role', 25),
    ('system:permission:list', '权限列表', 'system', 'system:permission', 31),
    ('system:permission:query', '权限查询', 'system', 'system:permission', 32),
    ('system:permission:add', '权限新增', 'system', 'system:permission', 33),
    ('system:permission:edit', '权限编辑', 'system', 'system:permission', 34),
    ('system:permission:del', '权限删除', 'system', 'system:permission', 35),
    ('system:client:list', '客户端列表', 'system', 'system:client', 41),
    ('system:client:query', '客户端查询', 'system', 'system:client', 42),
    ('system:client:add', '客户端新增', 'system', 'system:client', 43),
    ('system:client:edit', '客户端编辑', 'system', 'system:client', 44),
    ('system:client:del', '客户端删除', 'system', 'system:client', 45),
    ('oss:file:list', '文件列表', 'oss', 'oss:file', 111),
    ('oss:file:upload', '文件上传', 'oss', 'oss:file', 112),
    ('oss:file:download', '文件下载', 'oss', 'oss:file', 113),
    ('oss:file:delete', '文件删除', 'oss', 'oss:file', 114),
    ('oss:bucket:list', '存储桶列表', 'oss', 'oss:bucket', 121),
    ('oss:bucket:create', '存储桶创建', 'oss', 'oss:bucket', 122),
    ('oss:bucket:delete', '存储桶删除', 'oss', 'oss:bucket', 123)
) AS v(code, name, module, parent_code, sort)
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission p
    WHERE p.permission_code = v.code AND COALESCE(p.deleted, 0) = 0
);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_key = 'super_admin'
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_permission rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 默认 SSO 客户端（示例接入方，接入方配置 client-id / client-secret 与此一致）
INSERT INTO sys_sso_client (client_id, client_name, client_secret, redirect_uri, is_enabled)
SELECT 'order-service', 'Order Service', 'uiam-sso-secret', '*', 1
WHERE NOT EXISTS (
    SELECT 1 FROM sys_sso_client WHERE client_id = 'order-service' AND COALESCE(deleted, 0) = 0
);
