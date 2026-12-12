// Cliente HTTP único: agrega el JWT y convierte los ApiError del back en excepciones con errores por campo.
const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

export const getToken = () => localStorage.getItem('token');
export const getUser = () => JSON.parse(localStorage.getItem('user') || 'null');
export const setSesion = (d) => { localStorage.setItem('token', d.token); localStorage.setItem('user', JSON.stringify({ username: d.username, nombre: d.nombre, rol: d.rol })); };
export const clearSesion = () => { localStorage.removeItem('token'); localStorage.removeItem('user'); };

export async function api(path, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const token = getToken();
  if (auth && token) headers.Authorization = `Bearer ${token}`;
  let res;
  try {
    res = await fetch(BASE + path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
  } catch {
    throw { status: 0, mensaje: 'No se pudo conectar con el servidor (¿está encendido el back en el puerto 8080?)', errores: {} };
  }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    if (res.status === 401 && token) { clearSesion(); window.dispatchEvent(new Event('sesion-vencida')); }
    throw { status: res.status, mensaje: data?.mensaje || 'Error inesperado', errores: data?.errores || {} };
  }
  return data;
}
