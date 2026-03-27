import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        // 使用新的现代编译器 API（sass 1.77.0+ 支持）
        api: 'modern-compiler' // 或者 'modern'，取决于 sass 版本
      }
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:6666',
        changeOrigin: true
      }
    }
  }
})

