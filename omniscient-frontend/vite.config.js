/*
 * @Author: sjw
 * @Date: 2025-12-12 19:55:04
 * @LastEditTime: 2026-01-03 01:08:22
 * @Description: 
 * @FilePath: \omniscient-frontend\vite.config.js
 */
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  server: {
    port: 9090, // 可以修改为其他端口，如 3000、8080
    host: true, // 启用本地网络访问
    proxy: {
      '/api': {
        target: 'http://localhost:1997', // 后端接口地址
        changeOrigin: true, // 开启跨域
      }
    }
  },
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        // 全局导入Sass变量和混合，避免重复导入
        additionalData: `
          @use "@/assets/styles/_variables.scss" as vars;
          @use "@/assets/styles/_mixins.scss" as mixins;
        `,
        silenceDeprecations: ['import', 'legacy-js-api']
      }
    }
  }
})