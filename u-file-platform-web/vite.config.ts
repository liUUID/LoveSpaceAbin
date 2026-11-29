import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3002,
    proxy: {
      // 文件平台后端
      '/file': { target: 'http://localhost:8082', changeOrigin: true },
      // SSO 回调
      '/sso': { target: 'http://localhost:8082', changeOrigin: true }
    }
  }
})
