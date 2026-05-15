import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vite.dev/config/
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
      '/api/achievement': {
        target: 'http://localhost:8201',
        changeOrigin: true
      },
      '/api/multimedia': {
        target: 'http://localhost:8301',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/multimedia/, '/multimedia')
      },
      '/api/chat': {
        target: 'http://localhost:8301',
        changeOrigin: true
      },
      '/api/training': {
        target: 'http://localhost:8301',
        changeOrigin: true
      },
      '/api/log': {
        target: 'https://www.daxuesoutijiang.com',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/log/, '/api/log')
      },
      '/api': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/admin': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/ws': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        ws: true
      }
    }
  }
})
