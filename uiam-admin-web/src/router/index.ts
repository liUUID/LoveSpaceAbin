import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

// 路由配置 - 菜单写在代码里，通过权限码控制显示
 const routes: RouteRecordRaw[] = [
   {
     path: '/login',
     name: 'Login',
     component: () => import('@/views/login/index.vue'),
     meta: { title: '登录', requiresAuth: false }
   },
   {
     path: '/login-sso',
     name: 'SsoLogin',
     component: () => import('@/views/sso-login/index.vue'),
     meta: { title: 'SSO 登录', requiresAuth: false }
   },
   {
     path: '/',
     component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled', requiresAuth: true, order: 1 }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: {
          title: '用户管理',
          icon: 'User',
          requiresAuth: true,
          permission: 'system:user',
          order: 2
        }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: {
          title: '角色管理',
          icon: 'Key',
          requiresAuth: true,
          permission: 'system:role',
          order: 3
        }
      },
      {
        path: 'system/permission',
        name: 'SystemPermission',
        component: () => import('@/views/system/permission/index.vue'),
        meta: {
          title: '权限码管理',
          icon: 'Lock',
          requiresAuth: true,
          permission: 'system:permission',
          order: 4
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  const token = userStore.token

  // 已登录但用户信息缺失（如刷新页面），重新拉取用户信息与权限
  if (token && !userStore.userInfo) {
    try {
      await userStore.getInfo()
    } catch (e) {
      // token 失效：清空并回到登录页
      userStore.token = ''
      localStorage.removeItem('satoken')
    }
  }

  if (to.meta.requiresAuth !== false && !userStore.token) {
    const hasQuery = to.query && Object.keys(to.query).length > 0
    next(hasQuery ? { path: '/login', query: to.query } : '/login')
  } else if (to.path === '/login' && userStore.token) {
    next('/')
  } else {
    next()
  }
})

export default router
