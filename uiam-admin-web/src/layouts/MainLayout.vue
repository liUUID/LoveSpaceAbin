<template>
  <div class="main-layout">
    <!-- 侧边栏（悬浮毛玻璃） -->
    <aside class="sidebar" :class="{ collapsed: isCollapse }">
      <div class="logo">
        <div class="logo-mark">U</div>
        <span v-if="!isCollapse" class="logo-text">UIAM</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :router="true"
        class="side-menu"
      >
        <template v-for="route in filterRoutes" :key="route.path">
          <el-menu-item :index="route.path">
            <el-icon><component :is="route.meta?.icon" /></el-icon>
            <template #title>{{ route.meta?.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>

    <!-- 右侧区域 -->
    <div class="right-area">
      <!-- 顶栏（悬浮毛玻璃） -->
      <header class="topbar">
        <div class="topbar-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>

        <div class="topbar-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="34" class="user-avatar">
                {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="info">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 主内容区 -->
      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const filterRoutes = computed(() => {
  return router.getRoutes()
    .filter(r => r.meta?.order !== undefined && r.meta?.title)
    .filter(r => !r.meta?.permission || userStore.hasPermi(r.meta.permission as string))
    .sort((a, b) => {
      const orderA = Number(a.meta?.order ?? 999)
      const orderB = Number(b.meta?.order ?? 999)
      return orderA - orderB
    })
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'info') {
    // 个人中心
  }
}
</script>

<style scoped>
.main-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  padding: 14px;
  gap: 14px;
  overflow: hidden;
}

/* —— 侧边栏 —— */
.sidebar {
  display: flex;
  flex-direction: column;
  width: 224px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.55);
  -webkit-backdrop-filter: blur(28px) saturate(190%);
  backdrop-filter: blur(28px) saturate(190%);
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 26px;
  box-shadow: var(--shadow-soft);
  transition: width 0.3s cubic-bezier(0.34, 1.2, 0.64, 1);
  overflow: hidden;
}

.sidebar.collapsed {
  width: 74px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 60px;
  padding: 0 18px;
  flex-shrink: 0;
}

.logo-mark {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #0a84ff 0%, #5e5ce6 55%, #bf5af2 100%);
  box-shadow: 0 6px 16px rgba(94, 92, 230, 0.4);
  flex-shrink: 0;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.5px;
  color: #1d1d1f;
}

.side-menu {
  flex: 1;
  border-right: none !important;
  background: transparent !important;
  padding: 6px 10px;
  overflow-y: auto;
}

.side-menu :deep(.el-menu-item) {
  height: 46px;
  line-height: 46px;
  margin-bottom: 4px;
  border-radius: 14px;
  color: #3a3a3c;
  font-weight: 500;
  transition: all 0.2s ease;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(10, 132, 255, 0.08) !important;
  color: #0a84ff;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(10, 132, 255, 0.92), rgba(94, 92, 230, 0.92)) !important;
  color: #fff !important;
  box-shadow: 0 8px 20px rgba(10, 132, 255, 0.35);
}

.side-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #fff;
}

/* —— 右侧区域 —— */
.right-area {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  gap: 14px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 18px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.55);
  -webkit-backdrop-filter: blur(28px) saturate(190%);
  backdrop-filter: blur(28px) saturate(190%);
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 22px;
  box-shadow: var(--shadow-soft);
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #6e6e73;
  transition: color 0.2s ease;
}

.collapse-btn:hover {
  color: #0a84ff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  transition: background 0.2s ease;
}

.user-info:hover {
  background: rgba(10, 132, 255, 0.08);
}

.user-avatar {
  background: linear-gradient(135deg, #0a84ff, #bf5af2);
  color: #fff;
  font-weight: 700;
  border: 2px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 12px rgba(94, 92, 230, 0.35);
}

.username {
  font-size: 14px;
  font-weight: 600;
  color: #1d1d1f;
}

.content {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 4px;
}
</style>
