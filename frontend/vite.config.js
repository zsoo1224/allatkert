import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// A /auth és /api kéréseket a Vite dev szerver továbbítja a Spring Boot backendnek,
// így nincs szükség CORS beállításra.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/auth': 'http://localhost:9090',
      '/api': 'http://localhost:9090',
    },
  },
})
