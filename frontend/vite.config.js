import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Front principal en el puerto 5500 (el back está en 8080 y el simulador en 5600)
export default defineConfig({ plugins: [react()], server: { port: 5500, strictPort: true } });
