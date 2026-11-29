<template>
  <div class="home-container">
    <!-- 统计卡片：仅超级管理员可见 -->
    <div v-if="isSuperAdmin" class="stat-grid">
      <el-card class="stat-card" shadow="never">
        <div class="stat-item">
          <div class="stat-icon" style="--c1:#0a84ff;--c2:#64d2ff">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.userCount }}</p>
            <p class="stat-label">用户总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="never">
        <div class="stat-item">
          <div class="stat-icon" style="--c1:#34c759;--c2:#64d2ff">
            <el-icon><Key /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.roleCount }}</p>
            <p class="stat-label">角色总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="never">
        <div class="stat-item">
          <div class="stat-icon" style="--c1:#5e5ce6;--c2:#bf5af2">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.permissionCount }}</p>
            <p class="stat-label">权限码总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="never">
        <div class="stat-item">
          <div class="stat-icon" style="--c1:#ff375f;--c2:#ff9500">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.onlineCount }}</p>
            <p class="stat-label">在线人数</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 在线用户列表：仅超级管理员可见 -->
    <el-card v-if="isSuperAdmin" class="panel-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">在线用户</span>
          <el-button size="small" round @click="loadOnlineUsers">刷新</el-button>
        </div>
      </template>
      <el-table :data="onlineUsers" v-loading="onlineLoading" size="default">
        <el-table-column prop="userId" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="deviceCount" label="会话数" width="90" />
        <el-table-column prop="lastLoginTime" label="最后登录时间" width="190" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleKick(row)">强制下线</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="panel-card">
      <template #header>
        <span class="card-title">欢迎使用 UIAM 统一身份认证系统</span>
      </template>
      <div class="welcome-content">
        <p>UIAM（Unified Identity & Access Management）是一套企业级统一身份认证解决方案。</p>
        <ul>
          <li>基于 Sa-Token 认证框架，支持 SSO 单点登录</li>
          <li>采用权限码模式，灵活控制用户权限</li>
          <li>提供 Starter 客户端，零代码接入旧系统</li>
          <li>支持多数据源，满足复杂业务场景</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStatistics, getOnlineUsers, kickOnlineUser } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const isSuperAdmin = computed(() =>
  userStore.userInfo?.roles?.includes('super_admin') ?? false
)

const stats = ref({
  userCount: 0,
  roleCount: 0,
  permissionCount: 0,
  onlineCount: 0
})

const onlineUsers = ref<any[]>([])
const onlineLoading = ref(false)

const loadOnlineUsers = async () => {
  onlineLoading.value = true
  try {
    const res = await getOnlineUsers()
    onlineUsers.value = res.data
  } catch (e) {
    console.error('加载在线用户失败', e)
  } finally {
    onlineLoading.value = false
  }
}

const handleKick = (row: any) => {
  ElMessageBox.confirm(`确定将用户 "${row.username}" 强制下线吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await kickOnlineUser(row.userId)
      ElMessage.success('已强制下线')
      loadOnlineUsers()
    } catch (e: any) {
      ElMessage.error(e?.message || '操作失败')
    }
  }).catch(() => {})
}

onMounted(async () => {
  if (!isSuperAdmin.value) return
  try {
    const res = await getStatistics()
    stats.value = res.data
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
  loadOnlineUsers()
})
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  transition: transform 0.25s cubic-bezier(0.34, 1.3, 0.64, 1), box-shadow 0.25s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lift) !important;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 54px;
  height: 54px;
  border-radius: 17px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  color: #fff;
  background: linear-gradient(135deg, var(--c1), var(--c2));
  box-shadow: 0 10px 24px color-mix(in srgb, var(--c1) 38%, transparent);
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  letter-spacing: -0.5px;
  color: #1d1d1f;
  margin: 0;
  line-height: 1.1;
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: #86868b;
  margin: 6px 0 0 0;
}

.panel-card {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1d1d1f;
}

.welcome-content {
  line-height: 2;
  color: #3a3a3c;
}

.welcome-content ul {
  margin: 0;
  padding-left: 20px;
}

/* 响应式 */
@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
