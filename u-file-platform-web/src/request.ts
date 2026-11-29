import axios from 'axios'

// 文件平台 axios 实例
const service = axios.create({ baseURL: '', timeout: 60000 })

// 响应拦截：401 → 跳 SSO 登录（登录成功后跳回当前页）
service.interceptors.response.use(
  (resp) => resp,
  (error) => {
    if (error?.response?.status === 401) {
      window.location.href = '/sso/login?back=' + encodeURIComponent(window.location.href)
    }
    return Promise.reject(error)
  }
)

export default service
