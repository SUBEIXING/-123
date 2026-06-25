import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  define: {
    global: 'globalThis'
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    proxy: {
      // ========== 通过网关访问所有后端服务 ==========
      '/api': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/admin': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      // ========== WebSocket 通过网关 ==========
      '/ws': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        ws: true
      }
    }
  }
})
