import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// Chỉ proxy những gì thật sự là backend. Các đường dẫn trang như /auth, /products,
// /cart... KHÔNG được proxy: nếu proxy, Spring sẽ trả index.html đã build cũ
// thay vì bản Vite đang chạy.
const backend = 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': backend,
      '/uploads': backend,
      '/images': backend,
    },
  },
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
  },
})