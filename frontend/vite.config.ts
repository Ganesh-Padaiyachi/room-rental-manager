import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    host: true, // listen on LAN (0.0.0.0) so phones on same Wi‑Fi can connect
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
