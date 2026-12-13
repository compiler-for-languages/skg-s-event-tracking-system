import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
// Vite is used as the frontend toolchain only. All business logic lives in the
// Java Spring Boot backend, which is proxied under /api during development.
export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true,
            },
        },
    },
    preview: {
        port: 4173,
    },
});
