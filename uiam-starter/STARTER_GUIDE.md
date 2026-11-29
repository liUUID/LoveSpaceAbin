# uiam-starter 接入指南

> **UIAM SSO Client Starter** — 为任意 Spring Boot 3 应用提供零代码（极少量配置）的 SSO 单点登录与权限校验能力。
> 接入方无需自行实现登录页，认证中心统一提供 SSO 登录门户。
>
> **一句话：加依赖、配地址、写注解，登录页用认证中心的统一门户。**

---

## 目录

- [概述](#概述)
- [快速开始](#快速开始)
- [配置项详解](#配置项详解)
- [架构原理](#架构原理)
- [认证流程说明](#认证流程说明)
- [接入步骤（详细）](#接入步骤详细)
- [开发与生产环境](#开发与生产环境)
- [自定义与高级配置](#自定义与高级配置)
- [安全建议](#安全建议)
- [常见问题](#常见问题)
- [API 参考](#api-参考)
- [项目依赖与版本](#项目依赖与版本)
- [更新日志](#更新日志)

---

## 概述

uiam-starter 是 UIAM 统一身份认证系统的 **SSO 客户端 SDK**，封装了 Sa-Token SSO 模式三的客户端逻辑和远程权限获取逻辑。

### 适用场景

- **旧系统接入 SSO** — 已有业务系统，引入依赖即可加入统一登录体系
- **微服务权限统一** — 多个微服务共享同一认证中心和权限数据源
- **权限数据外置** — 不在每个服务中维护权限数据，统一由认证中心管理

### 核心能力

| 能力 | 说明 |
|------|------|
| SSO 单点登录 | 自动拦截未登录请求，重定向到认证中心统一登录页 |
| 统一登录门户 | 接入方无需开发登录页，认证中心提供 `/login-sso` 专用 SSO 登录页 |
| 单点登出 (SLO) | 一处登出，所有接入方自动失效 |
| 远程权限拉取 | 实时从认证中心获取用户权限/角色列表 |
| 本地权限缓存 | 可配置 TTL，减少远程调用次数 |
| 注解开箱即用 | `@SaCheckLogin`、`@SaCheckPermission`、`@SaCheckRole` 等 |

---

## 快速开始

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.uiam</groupId>
    <artifactId>uiam-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 添加配置

```yaml
uiam:
  sso:
    server-url: http://localhost:3000   # 认证中心地址（开发环境指向 Vite proxy）
    client-id: my-app                    # 客户端唯一标识
```

### 3. 使用注解

```java
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @SaCheckLogin
    @GetMapping("/list")
    public R<List<Order>> list() {
        return R.ok(orderService.list());
    }

    @SaCheckPermission("order:create")
    @PostMapping("/create")
    public R<Void> create(@RequestBody Order order) {
        orderService.create(order);
        return R.ok();
    }
}
```

### 4. 启动验证

启动四个服务：

```bash
# 终端 1: 认证中心后端
cd uiam-admin && mvn spring-boot:run

# 终端 2: 认证中心前端
cd uiam-admin-web && npm run dev

# 终端 3: 接入方后端
cd your-app && mvn spring-boot:run

# 终端 4: 接入方前端（如有）
cd your-app/frontend && npm run dev
```

访问接入方受保护接口 → 自动跳转认证中心 `/login-sso` → 登录 → 回跳 ✅

---

## 配置项详解

### uiam.sso.* — SSO 客户端配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `uiam.sso.enabled` | boolean | `true` | 是否启用 SSO |
| `uiam.sso.server-url` | String | `http://localhost:8080` | 认证中心后端地址（模式三通过 HTTP 通信） |
| `uiam.sso.client-id` | String | `default-client` | 客户端标识（需在认证中心注册） |
| `uiam.sso.client-secret` | String | `uiam-sso-secret` | 客户端密钥（需与认证中心注册一致） |
| `uiam.sso.login-path` | String | `/sso/login` | 客户端 SSO 回调路径 |
| `uiam.sso.is-slo` | boolean | `true` | 是否启用单点登出 |
| `uiam.sso.is-check-sign` | boolean | `true` | 是否校验接口签名（生产必须 true） |
| `uiam.sso.exclude-paths` | List | 见下方 | 不触发 SSO 的路径 |

**默认排除路径**：`/error`, `/static/**`, `/public/**`, `/assets/**`, `/favicon.ico`

### uiam.permission.* — 远程权限配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `uiam.permission.remote-url` | String | `http://localhost:8080` | 权限查询接口地址 |
| `uiam.permission.cache-enabled` | boolean | `true` | 是否开启本地缓存 |
| `uiam.permission.cache-ttl` | int | `300` | 缓存过期秒数 |

### 完整配置示例

```yaml
uiam:
  sso:
    enabled: true
    server-url: http://sso.example.com
    client-id: order-service
    client-secret: my-secret
    exclude-paths:
      - /error
      - /static/**
      - /public/**
      - /api/webhook/**
  permission:
    remote-url: http://sso.example.com
    cache-enabled: true
    cache-ttl: 600

sa-token:
  token-name: satoken
  timeout: 86400
  active-timeout: 1800
  is-log: true
```

---

## 架构原理

### 核心组件

| 组件 | 类 | 职责 |
|------|-----|------|
| 自动配置 | `UiamAutoConfiguration` | 注册所有 bean、拦截器 |
| 客户端配置 | `UiamProperties` | 绑定 `uiam.*` 配置 |
| SSO 拦截器 | `UiamSsoInterceptor` | 拦截未登录请求、校验 ticket、重定向 |
| SSO 回调 | `SsoLoginCallbackController`(接入方实现) | 处理 `/sso/login` ticket 回调 |
| 权限接口 | `UiamStpInterface` | 远程拉取权限/角色列表 |

### SSO 完整时序

```mermaid
sequenceDiagram
    participant User as 浏览器
    participant Client as 接入方后端
    participant Vite as Vite Proxy(admin-web)
    participant Server as 认证中心后端
    participant Login as 认证中心前端(/login-sso)

    User->>Client: 访问 /order/list
    Client->>Client: UiamSsoInterceptor 检测未登录
    Client->>User: 302 → /sso/auth?redirect=...
    User->>Vite: GET /sso/auth?redirect=...
    Vite->>Server: 代理到后端
    Server->>Server: StpUtil.isLogin()? 否
    Server->>User: 302 → /login-sso?redirect=...
    User->>Login: GET /login-sso?redirect=...
    Login->>Login: 渲染 SSO 登录页
    User->>Login: 输入 admin/admin123
    Login->>Server: POST /auth/login (Vite proxy)
    Server->>Server: AuthController.login() → StpUtil.login()
    Server-->>Login: 200 + Set-Cookie(satoken)
    Login->>Login: JS rewrite redirect origin to localhost:3000
    Login->>Vite: window.location = /sso/auth?redirect=... (cookie ✓)
    Vite->>Server: 代理到后端
    Server->>Server: StpUtil.isLogin()? 是
    Server->>Server: SaSsoServerProcessor → 签发 ticket
    Server->>User: 302 → /sso/login?ticket=xxx&back=/order/list
    User->>Client: GET /sso/login?ticket=xxx&back=/order/list
    Client->>Client: SsoLoginCallbackController 校验 ticket
    Client->>Client: StpUtil.login(loginId) → 创建本地会话
    Client->>User: 302 → /order/list
    User->>Client: GET /order/list (已登录)
    Client-->>User: 200 → 订单数据 ✅
```

---

## 认证流程说明

### 关键设计

| 环节 | 说明 |
|------|------|
| **统一登录页** | 认证中心前端提供 `/login-sso` 路由，所有接入方共享此登录页面 |
| **Cookie 同源** | 开发环境下，前端 AJAX 登录请求和后端 SSO 回调请求均通过 Vite proxy，cookie 在 `localhost:3000` 同域下传递 |
| **Origin 重写** | SSO 登录页在登录成功后，将 redirect URL 的 origin 从后端端口 (8080) 重写为当前 Vite 端口 (3000) |
| **回调节点** | 接入方需要自行实现 `SsoLoginCallbackController` 处理 `/sso/login` 回调（验证 ticket 后跳转 back URL） |
| **权限数据** | 通过 REST API 远程拉取，非直接读 Redis |

### 开发环境 Cookie 传递

```
Vite dev server (:3000)                  Spring Boot (:8080)
┌─────────────────────┐                 ┌─────────────────────┐
│  /login-sso         │                 │                     │
│  POST /auth/login ──┼─── Vite proxy ──▶  Set-Cookie: token  │
│                     │◀─────────────────  (for :3000)        │
│  window.location =  │                 │                     │
│  /sso/auth?redirect │                 │                     │
│  (cookie sent ✓) ───┼─── Vite proxy ──▶  StpUtil.isLogin() │
│                     │◀─────────────────  = true ✅           │
└─────────────────────┘                 └─────────────────────┘
```

---

## 接入步骤（详细）

### Step 1：准备认证中心

确保认证中心已启动并可访问（默认 admin 账号 `admin/admin123`）：

```bash
cd uiam-admin && mvn spring-boot:run   # :8080
cd uiam-admin-web && npm run dev        # :3000
```

### Step 2：引入依赖

```xml
<dependency>
    <groupId>com.uiam</groupId>
    <artifactId>uiam-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Step 3：配置 application.yml

```yaml
uiam:
  sso:
    enabled: true
    server-url: http://localhost:3000   # 开发环境用 Vite proxy
    client-id: my-app
    client-secret: uiam-sso-secret
```

### Step 4：无需实现回调（Starter 已内置）

认证中心签发 ticket 后重定向回接入方的 `/sso/login`。**Starter 已自动提供 `SsoClientController`**，
内部通过 `SaSsoClientProcessor.instance.dister()` 完成 ticket 校验、本地登录、回跳 `back` 地址。

接入方**无需编写任何 SSO 代码**，仅需保证自己的启动类不在 `com.uiam.starter` 包下（避免重复扫描）。

### Step 5：使用权限注解

```java
@SaCheckLogin
@GetMapping("/profile")
public R<UserProfile> getProfile() {
    Long userId = StpUtil.getLoginIdAsLong();
    return R.ok(userService.getProfile(userId));
}

@SaCheckPermission("order:export")
@GetMapping("/export")
public R<Void> export() {
    return R.ok("导出成功");
}
```

---

## 开发与生产环境

### 开发环境配置

| 组件 | 端口 | 说明 |
|------|------|------|
| 认证中心后端 | 8080 | Spring Boot |
| 认证中心前端 | 3000 | Vite dev server (含 proxy) |
| 接入方后端 | 8081 | Spring Boot |
| 接入方前端 | 3001 | Vite dev server (可选) |

认证中心前端的 Vite proxy 配置：

```typescript
// uiam-admin-web/vite.config.ts
proxy: {
  '/api':    { target: 'http://localhost:8080', rewrite: path => path.replace(/^\/api/, '') },
  '/sso':    { target: 'http://localhost:8080' },
  '/auth':   { target: 'http://localhost:8080' },
  // /login-sso 不代理，由 Vue Router 处理
}
```

### 生产环境配置

#### Nginx 统一代理

```
server {
    listen 443 ssl;
    server_name sso.example.com;

    root /opt/uiam-web/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;  # SPA fallback
    }

    location /api/ {
        proxy_pass http://localhost:8080/api/;
    }

    location /sso/ {
        proxy_pass http://localhost:8080/sso/;
    }

    location /auth/ {
        proxy_pass http://localhost:8080/auth/;
    }
}
```

#### 接入方配置

```yaml
uiam:
  sso:
    server-url: https://sso.example.com
```

前端 `auth-url` 配置（认证中心端）：

```yaml
uiam:
  sso:
    auth-url: /login-sso   # 同域相对路径
```

---

## 自定义与高级配置

### 覆盖默认 Bean

所有 Bean 均有 `@ConditionalOnMissingBean`，可直接覆盖：

```java
@Configuration
public class CustomConfig {

    @Bean
    public RestTemplate uiamRestTemplate() {
        // 自定义超时
        return new RestTemplate();
    }

    @Bean
    public UiamStpInterface uiamStpInterface(RestTemplate tmpl) {
        return new CustomStpInterface(properties, tmpl);
    }
}
```

### 禁用 SSO 拦截

如果只想用权限注解，不想用 SSO 拦截：

```yaml
uiam:
  sso:
    enabled: false
```

此时需自行调用 `StpUtil.login()` 创建会话。

### 多客户端部署

多个接入方使用同一认证中心：

```yaml
# 订单服务
uiam:
  sso:
    client-id: order-service

# 用户服务
uiam:
  sso:
    client-id: user-service
```

---

## 安全建议

1. **HTTPS** — 生产环境强制使用 HTTPS
2. **强密钥** — `client-secret` 使用强随机字符串
3. **注册客户端** — 认证中心设置 `allow_anon_client: false`，客户端显式注册
4. **合理超时** — `sa-token.timeout` 推荐 7200~86400 秒
5. **缓存 TTL** — 权限缓存 300~600 秒，敏感操作可关闭缓存

---

## 常见问题

### Q：登录后回调到接入方报 404？

接入方需要实现 `/sso/login` 端点处理 ticket 回调。参考 `SsoLoginCallbackController`。

### Q：开发环境下登录后无限重定向？

检查 Vite proxy 配置是否正确，以及前端登录页的 origin 重写逻辑是否生效。

### Q：权限注解不生效？

确认 `uiam.permission.remote-url` 可访问，检查认证中心 `/auth/permissions?userId=x` 接口返回格式。

---

## API 参考

### 认证中心端点

| 路径 | 方法 | 说明 |
|------|------|------|
| `/auth/login` | POST | 统一登录（JSON body） |
| `/auth/permissions` | GET | 用户权限列表 |
| `/auth/roles` | GET | 用户角色列表 |
| `/sso/auth` | GET | SSO 授权入口 |
| `/sso/pushS` | POST | 消息推送（ticket 校验 / 单点登出 / 数据拉取，需签名） |
| `/sso/signout` | GET | 直接单点登出 |

### 接入方端点（Starter 已自动提供）

| 路径 | 说明 |
|------|------|
| `/sso/login` | SSO 回调，接收 ticket + back 参数 |
| `/sso/logout` | 单点登出 |
| `/sso/logoutCall` | 接收认证中心登出回调 |

---

## 项目依赖与版本

| 依赖 | 版本 |
|------|------|
| Spring Boot | 3.2.x |
| Sa-Token | 1.45+ |
| JDK | 17+ |
| PostgreSQL | 15+ |
| Redis | 7.0+ |

---

## 更新日志

### v1.0.0

- SSO 模式三客户端自动配置
- 远程权限/角色拉取（带缓存）
- 请求拦截与自动重定向
- 单点登出 (SLO) 支持
- 所有 Bean 支持 `@ConditionalOnMissingBean`
- `SsoServerController` 接管 `/sso/auth` 未登录跳转到统一 SSO 登录页
- 前端登录页支持 SSO redirect origin 重写
- 登录页独立路由 `/login-sso`（不冲突管理后台 `/login`）

---

*uiam-starter · UIAM 统一身份认证系统 · MIT License*