import type { App } from 'vue'
import { useUserStore } from '@/stores/user'

/**
 * 全局自定义指令
 * v-hasPermi: 权限码指令，根据用户权限控制元素显示
 */
export default (app: App) => {
  // 权限码指令
  app.directive('hasPermi', {
    mounted(el: any, binding: any) {
      const { value } = binding
      const userStore = useUserStore()
      const { permissions } = userStore
      
      // 如果没有配置权限码，默认显示
      if (!value) return
      
      // 支持单个权限码或权限码数组
      const hasPermission = Array.isArray(value)
        ? value.some(p => permissions.includes(p))
        : permissions.includes(value)
      
      if (!hasPermission) {
        // 没有权限，移除元素
        el.parentNode?.removeChild(el)
      }
    }
  })
}