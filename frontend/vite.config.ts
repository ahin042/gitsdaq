import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      // 개발 중 /api 요청은 백엔드 서버로 넘긴다
      '/api': 'http://localhost:8080',
    },
  },
})
