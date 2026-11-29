import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, login as loginApi, logout as logoutApi } from '@/api/user'
import type { UserInfo, LoginForm } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('satoken') || '')
  const userInfo = ref<UserInfo | null>(null)
  const permissions = ref<string[]>([])

  // 登录
  async function login(form: LoginForm) {
    const res = await loginApi(form)
    token.value = res.data.token
    localStorage.setItem('satoken', res.data.token)
    await getInfo()
    return res
  }

  // 获取用户信息
  async function getInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
    permissions.value = res.data.permissions || []
    return res
  }

  // 登出（先通知服务端清会话，再清本地）
  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      // 即使服务端登出失败也清本地状态
    }
    token.value = ''
    userInfo.value = null
    permissions.value = []
    localStorage.removeItem('satoken')
  }

  // 检查是否有某个权限码
  function hasPermi(permission: string | string[]): boolean {
    if (Array.isArray(permission)) {
      return permission.some(p => permissions.value.includes(p))
    }
    return permissions.value.includes(permission)
  }

  return {
    token,
    userInfo,
    permissions,
    login,
    getInfo,
    logout,
    hasPermi
  }
})