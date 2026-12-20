import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const gateway = 'https://172.31.249.34'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': { target: gateway, changeOrigin: true, secure: false },
      '/ws': { target: gateway, changeOrigin: true, secure: false, ws: true },
    },
  },
})