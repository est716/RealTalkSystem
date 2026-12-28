import { fileURLToPath, URL } from 'node:url'
import path from 'path'  
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  // 開發時讓 HTTP 和 WebSocket 共用瀏覽器來源，由 Vite 轉送至 Spring Boot。
  server: { proxy: { '/api': 'http://127.0.0.1:8080', '/chatroom': { target: 'ws://127.0.0.1:8080', ws: true } } },
  plugins: [
    vue(),
    process.env.VUE_DEVTOOLS === 'true' && vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  build: {
    // 預設輸出供 JAR 打包，Codespaces 會從命令列改為前端自己的 dist。
    outDir: path.resolve(
    __dirname,
    '../../OneToOneRealtimeTalk/demo/src/main/resources/static/dist'
  ),
    assetsDir: 'assets',
  },
  // 使用根路徑載入資源，避免直接開啟房間網址時從子目錄尋找腳本。
  base: '/'
})
