<template>
  <div class="login-container">
    <!-- 开机动画（登录成功后播放，播完跳转主界面） -->
    <StartupScreen v-if="showStartup" :config="startupConfig" @done="onStartupDone" />

    <!-- 悬浮光球 -->
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>
    <div class="orb orb-4"></div>

    <!-- 毛玻璃登录卡片 -->
    <div class="login-card">
      <div class="brand-mark">
        <div class="brand-logo">U</div>
      </div>

      <div class="login-header">
        <h1>UIAM</h1>
        <p>统一身份认证系统 · Liquid Glass</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p>默认账号 admin · 密码 admin123</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import StartupScreen from '@/components/StartupScreen.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

// 开机动画
const showStartup = ref(false)
const startupConfig = computed(() => ({
  identity: userStore.userInfo?.nickname || userStore.userInfo?.username || 'UIAM',
  identityId: String(userStore.userInfo?.userId ?? ''),
  speed: 0.85,
  theme: 'light'
}))

const form = reactive({
  username: 'admin',
  password: 'admin123'
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    // 登录成功后先播放开机动画，动画结束再跳转
    // showStartup.value = true
    onStartupDone()            // 直接跳转，不播动画
  } catch (error) {
    console.error(error)
    ElMessage.error('登录失败，请检查账号密码')
  } finally {
    loading.value = false
  }
}

const onStartupDone = async () => {
  showStartup.value = false

  // 处理 SSO 重定向回跳
  const redirect = route.query.redirect as string | undefined
  if (redirect) {
    try {
      const u = new URL(redirect)
      window.location.href = window.location.origin + u.pathname + u.search
    } catch {
      await router.push('/')
    }
  } else {
    await router.push('/')
  }
}
</script>

<style scoped>
.login-container {
  position: relative;
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

/* 悬浮光球 */
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.65;
  animation: float 14s ease-in-out infinite;
}

.orb-1 {
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(10, 132, 255, 0.7), transparent 70%);
  top: -8%;
  left: -6%;
}

.orb-2 {
  width: 360px;
  height: 360px;
  background: radial-gradient(circle, rgba(94, 92, 230, 0.65), transparent 70%);
  bottom: -10%;
  right: -4%;
  animation-delay: -4s;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(100, 210, 255, 0.55), transparent 70%);
  top: 40%;
  right: 12%;
  animation-delay: -8s;
}

.orb-4 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, rgba(191, 90, 242, 0.5), transparent 70%);
  bottom: 16%;
  left: 10%;
  animation-delay: -11s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -40px) scale(1.08); }
  66% { transform: translate(-24px, 26px) scale(0.94); }
}

/* 毛玻璃卡片 */
.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  max-width: calc(100vw - 40px);
  padding: 48px 44px 36px;
  background: rgba(255, 255, 255, 0.55);
  -webkit-backdrop-filter: blur(32px) saturate(190%);
  backdrop-filter: blur(32px) saturate(190%);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 32px;
  box-shadow:
    0 0 0 1px rgba(255, 255, 255, 0.35) inset,
    0 24px 60px rgba(31, 38, 135, 0.22);
  animation: card-in 0.6s cubic-bezier(0.34, 1.3, 0.64, 1) both;
}

@keyframes card-in {
  from { opacity: 0; transform: translateY(24px) scale(0.96); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.brand-mark {
  display: flex;
  justify-content: center;
  margin-bottom: 22px;
}

.brand-logo {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #0a84ff 0%, #5e5ce6 55%, #bf5af2 100%);
  box-shadow: 0 12px 30px rgba(94, 92, 230, 0.45);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 0.5px;
  color: #1d1d1f;
  margin: 0 0 6px;
}

.login-header p {
  font-size: 14px;
  color: #6e6e73;
  margin: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 14px;
  letter-spacing: 4px;
}

.login-footer {
  text-align: center;
  margin-top: 22px;
}

.login-footer p {
  font-size: 12px;
  color: #86868b;
  margin: 0;
}
</style>
