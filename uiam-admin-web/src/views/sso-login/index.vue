<template>
  <div class="sso-container">
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>

    <div class="sso-card">
      <div class="brand-mark">
        <div class="brand-logo">U</div>
      </div>
      <div class="sso-logo">
        <h1>UIAM</h1>
        <p>SSO 统一身份认证 · Liquid Glass</p>
      </div>

      <div class="tabs">
        <div class="tab active" onclick="window.switchTab('login')">登录</div>
        <div class="tab" onclick="window.switchTab('register')">注册</div>
      </div>

      <div id="login-form">
        <div v-if="alertMsg" :class="['alert', alertType === 'error' ? 'alert-error' : 'alert-success']">{{ alertMsg }}</div>
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" placeholder="请输入用户名" autocomplete="username" @keyup.enter="doLogin">
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" autocomplete="current-password" @keyup.enter="doLogin">
        </div>
        <button class="btn btn-primary" :disabled="loading" @click="doLogin">
          <span v-if="loading" class="spinner"></span>{{ loading ? '登录中...' : '登 录' }}
        </button>
      </div>

      <div id="register-form" style="display:none">
        <div class="reg-info">
          <p>请联系管理员开通账号</p>
          <p style="margin-top:12px;color:#86868b;font-size:13px">或使用默认账号 <strong>admin / admin123</strong> 登录</p>
        </div>
        <button class="btn btn-primary" onclick="window.switchTab('login')">返回登录</button>
      </div>

      <div class="sso-footer">&copy; 2026 UIAM &middot; SSO 统一认证服务</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const username = ref('admin')
const password = ref('admin123')
const loading = ref(false)
const alertMsg = ref('')
const alertType = ref<'error' | 'success'>('error')

const redirectUrl = ref('/')

onMounted(() => {
  redirectUrl.value = (route.query.redirect as string) || '/'
  ;(window as any).switchTab = switchTab
})

function switchTab(name: string) {
  document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'))
  const loginForm = document.getElementById('login-form')
  const regForm = document.getElementById('register-form')
  if (loginForm) loginForm.style.display = name === 'login' ? 'block' : 'none'
  if (regForm) regForm.style.display = name === 'register' ? 'block' : 'none'
  const tabs = document.querySelectorAll('.tab')
  if (tabs.length >= 2) {
    tabs[name === 'login' ? 0 : 1].classList.add('active')
  }
  alertMsg.value = ''
}

function showAlert(msg: string, type: 'error' | 'success') {
  alertMsg.value = msg
  alertType.value = type
}

async function doLogin() {
  if (!username.value.trim()) { showAlert('请输入用户名', 'error'); return }
  if (!password.value) { showAlert('请输入密码', 'error'); return }

  loading.value = true
  alertMsg.value = ''
  try {
    await userStore.login({ username: username.value.trim(), password: password.value })
    showAlert('登录成功，正在跳转...', 'success')
    setTimeout(() => {
      try {
        const u = new URL(redirectUrl.value)
        window.location.href = window.location.origin + u.pathname + u.search
      } catch {
        window.location.href = redirectUrl.value
      }
    }, 300)
  } catch (e: any) {
    showAlert(e?.response?.data?.msg || e?.message || '登录失败', 'error')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.sso-container {
  position: relative;
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background:
    radial-gradient(1100px 780px at 8% -12%, rgba(10, 132, 255, 0.50), transparent 62%),
    radial-gradient(1000px 720px at 96% 16%, rgba(94, 92, 230, 0.40), transparent 60%),
    radial-gradient(860px 860px at 46% 108%, rgba(100, 210, 255, 0.42), transparent 62%),
    radial-gradient(720px 560px at 82% 92%, rgba(191, 90, 242, 0.30), transparent 60%),
    #eef1f8;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.6;
  animation: float 14s ease-in-out infinite;
}

.orb-1 { width: 400px; height: 400px; background: radial-gradient(circle, rgba(10,132,255,0.7), transparent 70%); top: -10%; left: -6%; }
.orb-2 { width: 340px; height: 340px; background: radial-gradient(circle, rgba(94,92,230,0.65), transparent 70%); bottom: -10%; right: -4%; animation-delay: -5s; }
.orb-3 { width: 300px; height: 300px; background: radial-gradient(circle, rgba(191,90,242,0.5), transparent 70%); top: 45%; right: 14%; animation-delay: -9s; }

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(28px, -38px) scale(1.08); }
  66% { transform: translate(-22px, 24px) scale(0.94); }
}

.sso-card {
  position: relative;
  z-index: 1;
  max-width: 420px;
  width: 100%;
  margin: 20px;
  background: rgba(255, 255, 255, 0.55);
  -webkit-backdrop-filter: blur(32px) saturate(190%);
  backdrop-filter: blur(32px) saturate(190%);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 32px;
  padding: 40px 36px 28px;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.35) inset, 0 24px 60px rgba(31, 38, 135, 0.22);
  animation: card-in 0.6s cubic-bezier(0.34, 1.3, 0.64, 1) both;
}

@keyframes card-in {
  from { opacity: 0; transform: translateY(24px) scale(0.96); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.brand-mark { display: flex; justify-content: center; margin-bottom: 16px; }
.brand-logo {
  width: 60px; height: 60px; border-radius: 18px;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; font-weight: 700; color: #fff;
  background: linear-gradient(135deg, #0a84ff 0%, #5e5ce6 55%, #bf5af2 100%);
  box-shadow: 0 12px 30px rgba(94, 92, 230, 0.45);
}

.sso-logo { text-align: center; margin-bottom: 26px; }
.sso-logo h1 { font-size: 30px; font-weight: 700; letter-spacing: 0.5px; color: #1d1d1f; margin: 0; }
.sso-logo p { font-size: 14px; color: #6e6e73; margin-top: 6px; }

.tabs {
  display: flex;
  margin-bottom: 26px;
  padding: 4px;
  background: rgba(120, 120, 128, 0.12);
  border-radius: 12px;
}
.tab {
  flex: 1; text-align: center; padding: 8px 0;
  font-size: 14px; font-weight: 500; color: #6e6e73;
  cursor: pointer; border-radius: 9px;
  transition: all 0.25s cubic-bezier(0.34, 1.3, 0.64, 1);
}
.tab.active {
  color: #1d1d1f; background: rgba(255, 255, 255, 0.85);
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08);
  font-weight: 600;
}

.form-group { margin-bottom: 18px; }
.form-group label { display: block; font-size: 13px; color: #3a3a3c; margin-bottom: 6px; font-weight: 500; }
.form-group input {
  width: 100%; padding: 12px 14px;
  border: 1px solid rgba(60, 60, 67, 0.14);
  border-radius: 12px; font-size: 14px;
  background: rgba(255, 255, 255, 0.72);
  outline: none; box-sizing: border-box;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}
.form-group input:focus {
  border-color: #0a84ff;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.16);
}

.btn {
  width: 100%; padding: 12px; border: none; border-radius: 14px;
  font-size: 15px; font-weight: 600; letter-spacing: 4px; cursor: pointer;
  transition: all 0.25s cubic-bezier(0.34, 1.3, 0.64, 1);
}
.btn-primary {
  background: linear-gradient(135deg, #0a84ff 0%, #5e5ce6 100%);
  color: #fff;
  box-shadow: 0 8px 22px rgba(10, 132, 255, 0.35);
}
.btn-primary:hover { transform: translateY(-1px); box-shadow: 0 12px 30px rgba(10, 132, 255, 0.45); }
.btn-primary:disabled { opacity: 0.6; cursor: not-allowed; transform: none; }

.alert { padding: 10px 14px; border-radius: 12px; font-size: 13px; margin-bottom: 16px; }
.alert-error { background: rgba(255, 55, 95, 0.12); color: #d70015; border: 1px solid rgba(255, 55, 95, 0.3); }
.alert-success { background: rgba(52, 199, 89, 0.12); color: #248a3d; border: 1px solid rgba(52, 199, 89, 0.3); }

.sso-footer { text-align: center; margin-top: 20px; font-size: 12px; color: #86868b; }
.reg-info { text-align: center; padding: 20px; color: #3a3a3c; font-size: 14px; }

.spinner {
  display: inline-block; width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.3); border-top-color: #fff;
  border-radius: 50%; animation: spin 0.8s linear infinite;
  vertical-align: middle; margin-right: 6px;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
