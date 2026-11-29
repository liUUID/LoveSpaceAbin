<template>
  <div id="dsh-startup-root" class="dsu-root dsu-boot"></div>
</template>

<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import '../startup/splash.css'
import '../startup/assets-data.js'
import splashSource from '../startup/splash.js?raw'

const props = defineProps({
  // 覆盖默认配置；只传你想改的字段即可
  config: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['done'])

// 全部默认配置（与原 index.html 里的 window.__DSH_STARTUP__ 一致）
const DEFAULT_CONFIG = {
  enabled: true,
  mode: 'always',
  theme: 'light',
  speed: 0.85,
  requireInteraction: false,
  allowSkip: true,
  sound: true,
  voice: true,
  voiceLang: 'en',
  voiceName: '',
  voiceRate: 0.88,
  voicePitch: 0.85,
  voiceVolume: 0.9,
  voiceCue: true,
  voiceSource: 'asset',
  sfx: 'audio',
  voiceLead: 240,
  identity: 'UIAM USER',
  identityId: '0001',
  accessLevel: '1',
  brand1: 'UIAM',
  brand2: 'UNIFIED IDENTITY & ACCESS',
  brand3a: 'UIAM',
  brand3b: 'AUTH',
  orgZh: '统一身份',
  orgEn: 'UIAM',
  orgSub: 'UNIFIED IDENTITY & ACCESS',
  welcomeBox: 'UIAM',
  footer: 'POWERED BY UIAM',
  accent: '#0a84ff',
  glitchA: '#ff3b30',
  glitchB: '#2971b8'
}

// splash.js 是一段自执行 IIFE（原生脚本），用 new Function 运行以便支持重播。
let runSplash = null
try {
  runSplash = new Function(splashSource)
} catch (e) {
  console.error('[StartupScreen] 无法解析 splash.js', e)
}

function handleDone() {
  emit('done')
}

onMounted(() => {
  if (!runSplash) { emit('done'); return }
  // 重置状态，保证 v-if 重新挂载时能再次播放
  window.__DSH_STARTUP_SKIP__ = false
  window.__DSH_STARTUP_RUNNING__ = false
  window.__DSH_STARTUP_FINISHED__ = false
  // 合并配置
  window.__DSH_STARTUP__ = { ...DEFAULT_CONFIG, ...(props.config || {}) }
  // 监听结束事件
  window.addEventListener('dsh-startup:done', handleDone)
  // 运行动画
  try {
    runSplash()
  } catch (e) {
    console.error('[StartupScreen] 动画运行失败', e)
    emit('done')
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('dsh-startup:done', handleDone)
  try {
    if (window.__DSH_STARTUP_API__ && typeof window.__DSH_STARTUP_API__.dispose === 'function') {
      window.__DSH_STARTUP_API__.dispose()
    }
  } catch (e) { /* noop */ }
})
</script>
