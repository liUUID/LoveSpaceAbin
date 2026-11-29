# 接入方前端极简接入指南

> 后端接入 `uiam-starter` 后，接入方**前端无需写任何 SSO 登录页**，只需在未登录时跳转到认证中心统一登录页，登录成功后自动跳回本系统。

---

## 目录

- [整体流程](#整体流程)
- [方案一：axios 拦截器（系统默认，极简）](#方案一axios-拦截器系统默认极简)
- [Vite 开发代理配置](#vite-开发代理配置)
- [Nginx 生产代理配置](#nginx-生产代理配置)
- [方案二：uiam-sso-web SDK（可选）](#方案二uiam-sso-web-sdk可选)

---

## 整体流程

```
用户访问接入方前端页面
        │
        ▼
前端调用后端接口（axios）
        │
        ▼
后端 Starter 拦截器：未登录
   ├─ 整页跳转 → 302 到 /sso/login（自动进认证中心登录页）
   └─ AJAX 请求 → 401 JSON
        │
        ▼ (前端识别 401)
window.location.href = /sso/login?back=当前页面地址
        │
        ▼ (Vite/Nginx 代理到接入方后端)
接入方后端 /sso/login → 跳认证中心 /sso/auth
        │
        ▼
认证中心登录页 /login-sso（统一登录页）
        │ 登录成功
        ▼
签发 ticket → 跳回接入方 /sso/login → 校验 ticket → 登录
        │
        ▼
跳回 back（用户原始页面）✅
```

> 关键点：**登录页由认证中心统一提供，接入方前端零登录页代码**。

---

## 方案一：axios 拦截器（系统默认，极简）

在你的 axios 响应拦截器里加 4 行即可：

```js
// axios 实例
const service = axios.create({ baseURL: '/api' })

service.interceptors.response.use(
  (resp) => resp,
  (error) => {
    // 未登录：跳转到本系统 /sso/login，登录成功后跳回当前页
    if (error?.response?.status === 401) {
      window.location.href = '/sso/login?back=' + encodeURIComponent(window.location.href)
    }
    return Promise.reject(error)
  }
)
```

**说明：**
- 后端 `uiam-starter` 对 AJAX 请求统一返回 **HTTP 401**，前端据此识别并跳转。
- `/sso/login` 是 Starter 自动提供的回调路径（可在 `uiam.sso.login-path` 覆盖）。
- `back` 是登录成功后要跳回的地址，这里用当前页面地址。

---

## Vite 开发代理配置

接入方前端（Vite）需要把 `/sso`、`/api`、`/auth` 代理到**接入方自己的后端**：

```ts
// vite.config.ts
export default defineConfig({
  server: {
    proxy: {
      '/sso':  { target: 'http://localhost:8081', changeOrigin: true }, // 接入方后端
      '/api':  { target: 'http://localhost:8081', changeOrigin: true },
      '/auth': { target: 'http://localhost:8081', changeOrigin: true }
    }
  }
})
```

> 端口按你接入方后端实际端口改（上例 8081）。

---

## Nginx 生产代理配置

接入方前端与后端同域部署，统一由 Nginx 转发：

```nginx
server {
    listen 80;
    server_name app.example.com;   # 接入方域名

    root /opt/app-web/dist;
    index index.html;

    # SPA 前端
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 接入方后端
    location /sso/  { proxy_pass http://127.0.0.1:8081/sso/; }
    location /api/  { proxy_pass http://127.0.0.1:8081/api/; }
    location /auth/ { proxy_pass http://127.0.0.1:8081/auth/; }
}
```

---

## 方案二：uiam-sso-web SDK（可选）

如果你不想手写 axios 拦截器，可用我们提供的小前端包 `@uiam/sso-web`（框架无关）。

### 1. 安装

```bash
# 本地源码路径（项目内 uiam-sso-web 目录）
npm install <你的路径>/uiam-sso-web
```

### 2. 使用

```js
import axios from 'axios'
import { installUiamSso, ssoLogin, ssoLogout } from '@uiam/sso-web'

const service = axios.create({ baseURL: '/api' })

// 一行安装：自动接管 401 → 跳转 SSO 登录页
installUiamSso(service)

// 可选：自定义登录回调路径
installUiamSso(service, { loginPath: '/sso/login', logoutPath: '/sso/logout' })

// 主动登录（例如给"登录"按钮用）
ssoLogin()                       // 登录后跳回当前页
ssoLogin('http://app.example.com/order')  // 登录后跳指定页

// 单点登出（会触发全端下线）
ssoLogout()
```

### 3. SDK 提供的 API

| 函数 | 说明 |
|------|------|
| `installUiamSso(instance, options?)` | 给 axios 实例挂载 401 拦截，自动跳登录 |
| `ssoLogin(back?, loginPath?)` | 主动跳 SSO 登录页 |
| `ssoLogout(back?, logoutPath?)` | 单点登出 |

> 方案一与方案二**二选一**。系统默认支持方案一（零依赖），方案二只是把拦截器封装成包，减少重复代码。

---

## 附：接入方完整最小配置（后端 + 前端）

```yaml
# 接入方后端 application.yml
uiam:
  sso:
    server-url: http://localhost:8080    # 认证中心后端
    client-id: order-service            # 在认证中心注册的客户端标识
    client-secret: uiam-sso-secret      # 与认证中心注册一致
  permission:
    remote-url: http://localhost:8080
```

```js
// 接入方前端 axios 拦截器（方案一）
service.interceptors.response.use(
  (resp) => resp,
  (error) => {
    if (error?.response?.status === 401) {
      window.location.href = '/sso/login?back=' + encodeURIComponent(window.location.href)
    }
    return Promise.reject(error)
  }
)
```

至此，接入方前端即可复用认证中心统一登录页，登录成功后跳回本系统。
