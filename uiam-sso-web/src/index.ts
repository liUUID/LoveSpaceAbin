import type { AxiosInstance } from 'axios'

/**
 * UIAM SSO 前端接入 SDK（可选方案二）。
 *
 * 框架无关，只需传入你的 axios 实例即可自动接管 401 → 跳转 SSO 登录页。
 */

export interface UiamSsoWebOptions {
  /** 客户端 SSO 登录回调路径（由后端 Starter 提供），默认 /sso/login */
  loginPath?: string
  /** 客户端 SSO 登出路径，默认 /sso/logout */
  logoutPath?: string
}

/**
 * 安装 UIAM SSO 拦截。
 *
 * 当接口返回未登录（HTTP 401，或 HTTP 200 且 body.code === 401）时，
 * 自动跳转到 SSO 登录页，登录成功后跳回当前页面。
 *
 * @param instance 你的 axios 实例
 * @param options  配置（可选）
 */
export function installUiamSso(instance: AxiosInstance, options: UiamSsoWebOptions = {}): void {
  const { loginPath = '/sso/login' } = options

  instance.interceptors.response.use(
    (resp) => {
      const code = (resp?.data as { code?: number } | undefined)?.code
      if (code === 401) {
        ssoLogin(undefined, loginPath)
      }
      return resp
    },
    (error) => {
      if (error?.response?.status === 401) {
        ssoLogin(undefined, loginPath)
      }
      return Promise.reject(error)
    }
  )
}

/**
 * 主动跳转到 SSO 登录页。
 *
 * @param back      登录成功后回跳的地址，默认当前页面
 * @param loginPath 客户端 SSO 登录回调路径，默认 /sso/login
 */
export function ssoLogin(back?: string, loginPath = '/sso/login'): void {
  const target = back || window.location.href
  window.location.href = `${loginPath}?back=${encodeURIComponent(target)}`
}

/**
 * 单点登出（会触发全端下线）。
 *
 * @param back       登出后回跳地址，默认当前站点根路径
 * @param logoutPath 客户端 SSO 登出路径，默认 /sso/logout
 */
export function ssoLogout(back?: string, logoutPath = '/sso/logout'): void {
  const target = back || window.location.origin + '/'
  window.location.href = `${logoutPath}?back=${encodeURIComponent(target)}`
}
