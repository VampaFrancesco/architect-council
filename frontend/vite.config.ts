import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// In sviluppo (npm run dev) le chiamate a /api e /actuator vanno al backend Spring
// su localhost:8080: il browser vede un'unica origine, quindi niente CORS (ADR008).
// In Docker lo stesso ruolo lo svolge nginx (frontend/nginx.conf).
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
      '/actuator': 'http://localhost:8080',
    },
  },
})
