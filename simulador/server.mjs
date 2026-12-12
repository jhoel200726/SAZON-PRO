// Servidor estático mínimo (sin dependencias) para el simulador: http://localhost:5600
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';

const dir = dirname(fileURLToPath(import.meta.url));
createServer(async (_req, res) => {
  try {
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
    res.end(await readFile(join(dir, 'index.html')));
  } catch { res.writeHead(500); res.end('Error'); }
}).listen(5600, () => console.log('Simulador del sistema externo en http://localhost:5600'));
