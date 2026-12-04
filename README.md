# UIAM · Unified Identity & Access Management

<div align="center">

**企业级统一身份认证平台（SSO）**

Spring Boot 3/4 · Vue 3 · Sa-Token · PostgreSQL · Redis

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-17%2B-orange.svg)](#)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2%20%2F%204.0-brightgreen.svg)](#)
[![Vue](https://img.shields.io/badge/Vue-3.4-42b883.svg)](#)

</div>

UIAM 是一套**开箱即用的统一身份认证系统**。它提供统一登录门户、集中式用户/角色/权限管理、单点登录/单点登出能力，让任意业务系统像「用 QQ 登录」一样，几行配置即可接入统一认证，无需自行实现登录。

- 📖 **接入指南** → [docs/接入指南.md](docs/接入指南.md)
- 📦 **文件平台** → [docs/文件平台.md](docs/文件平台.md)
- 🎨 **设计方案** → [docs/UIAM设计方案.pdf](docs/UIAM设计方案.pdf)

---

## ✨ 特性

| 分类 | 能力 |
|------|------|
| **认证** | SSO 单点登录（Sa-Token 模式三）、单点登出（SLO）、强制下线广播 |
| **接入** | 零代码接入：引入 starter 依赖 + 配置即可，无需写任何 SSO 代码 |
| **权限** | 认证中心统一管理用户/角色/权限，客户端远程拉取 + 本地缓存 |
| **注解** | `@SaCheckLogin` / `@SaCheckPermission` / `@SaCheckRole` 开箱即用 |
| **多版本** | 同时支持 Spring Boot 3（`uiam-starter`）与 Spring Boot 4（`uiam-starter4`） |
| **文件平台** | 大文件分片上传、断点续传、秒传、下载、预览，本地/MinIO/阿里云 OSS 三存储 |
| **界面** | iOS 27 Liquid Glass 质感 + 开机动画 |
| **安全** | 接口签名校验、ticket 一次性、登录态共享（Redis） |

---

## 🏗 架构

```
                       浏览器（统一入口，类似 QQ 登录）
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
   ┌──────────┐      ┌──────────┐       ┌──────────┐
   │ 认证中心  │      │ 文件平台  │       │ 你的业务  │
   │ admin-web│      │ file-web │       │ 系统前端  │
   │  :3000   │      │  :3002   │       │  :3001   │
   └────┬─────┘      └────┬─────┘       └────┬─────┘
        │                 │                  │
        ▼                 ▼                  ▼
┌──────────────────────────────────────────────────────────┐
│                    认证中心后端  uiam-admin :8080           │
│   登录认证 · SSO ticket 签发 · 用户/角色/权限 · 在线管理      │
│           PostgreSQL（业务数据）+ Redis（会话/Ticket 共享）   │
└──────────────────────────┬───────────────────────────────┘
                           │  HTTP ticket 校验 / 权限拉取 / SLO 广播
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
  ┌────────────┐     ┌────────────┐     ┌────────────┐
  │ 文件平台后端 │     │ 业务系统 A   │     │ 业务系统 B   │
  │ :8082      │     │ (starter)   │     │ (starter4)  │
  │ Boot 4     │     │ Boot 3      │     │ Boot 4      │
  └────────────┘     └────────────┘     └────────────┘
```

**SSO 模式三**（HTTP ticket 校验）：客户端不在本地存票据，登录态统一由认证中心（Redis）维护，客户端通过 HTTP 校验 ticket。适合前后端分离、跨域、多端场景。

---

## 📦 模块说明

| 模块 | 说明 | 技术栈 |
|------|------|--------|
| `uiam-admin` | 认证中心后端（SSO 服务端） | Spring Boot 3.2 + Sa-Token 1.45 + MyBatis-Plus + PostgreSQL + Redis |
| `uiam-admin-web` | 认证中心前端 | Vue 3.4 + Vite 5 + Element Plus + Pinia + TypeScript |
| `uiam-starter` | SSO 客户端 starter（**Spring Boot 3**） | 自动配置 + Sa-Token SSO 客户端 |
| `uiam-starter4` | SSO 客户端 starter（**Spring Boot 4**） | 同 `uiam-starter`，仅替换 Sa-Token Boot 4 依赖 |
| `uiam-sso-web` | 前端接入 SDK（可选） | TypeScript，封装登录/登出跳转 |
| `u-file-platform` | 文件上传平台后端（SSO 客户端示例） | Spring Boot 4.0 + JPA + MinIO/OSS |
| `u-file-platform-web` | 文件上传平台前端 | Vue 3.4 + Element Plus + SparkMD5 |

---

## 🚀 快速开始

### 前置条件

- JDK 17+ · Maven 3.8+ · Node.js 18+
- PostgreSQL（认证中心用 `uiam_db`，文件平台用 `file_db`）
- Redis（认证中心会话/ticket 共享）

### 1. 初始化数据库

```bash
CREATE DATABASE uiam_db;
# 导入表结构与初始数据（含 admin 用户、菜单、权限、SSO 客户端种子）
psql -U postgres -d uiam_db -f uiam-admin/src/main/resources/sql/init.sql
```

### 2. 配置并启动认证中心

编辑 `uiam-admin/src/main/resources/application.yml`（数据库 / Redis 连接），然后：

```bash
cd uiam-admin && mvn spring-boot:run        # → :8080
cd uiam-admin-web && npm install && npm run dev   # → :3000
```

访问 http://localhost:3000 ，默认账号 **admin / admin123**。

### 3. 注册你的业务系统（客户端）

在认证中心数据库注册一个 SSO 客户端（`client-id` + `client-secret` 需与业务系统配置一致）：

```sql
INSERT INTO sys_sso_client (client_id, client_name, client_secret, redirect_uri, is_enabled, create_time, update_time, deleted)
VALUES ('my-app', '我的业务系统', 'uiam-sso-secret', '*', 1, now(), now(), 0);
```

### 4. 业务系统接入

```xml
<!-- Spring Boot 3 -->
<dependency>
    <groupId>com.uiam</groupId>
    <artifactId>uiam-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

```yaml
uiam:
  sso:
    server-url: http://localhost:8080   # 认证中心后端地址
    client-id: my-app                   # 与 sys_sso_client 注册一致
    client-secret: uiam-sso-secret
```

```java
@RestController
public class OrderController {
    @SaCheckLogin                        // 未登录自动跳 SSO
    @GetMapping("/orders")
    public String list() { return "OK"; }

    @SaCheckPermission("order:export")   // 权限码由认证中心统一配置
    @GetMapping("/export")
    public String export() { return "OK"; }
}
```

> 完整流程、配置项、前端接入、常见问题见 [**docs/接入指南.md**](docs/接入指南.md)。

---

## 🔗 相关文档

| 文档 | 内容 |
|------|------|
| [docs/接入指南.md](docs/接入指南.md) | SSO 接入全流程（客户端注册、依赖、配置、权限、前端、FAQ） |
| [docs/文件平台.md] 此项目以独立为 轻云盘 · u-file-platform 需要的小伙伴可以看github主页获取源码
| [docs/UIAM设计方案.pdf](docs/UIAM设计方案.pdf) | 系统设计方案 |
| [uiam-starter/STARTER_GUIDE.md](uiam-starter/STARTER_GUIDE.md) | Starter 详细使用指南 |
| [uiam-starter/FRONTEND_INTEGRATION.md](uiam-starter/FRONTEND_INTEGRATION.md) | 前端 401 跳转接入片段 |

---

## 📄 License

[MIT](LICENSE) © 2026 UIAM
