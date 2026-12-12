import { z } from 'zod';

// Cédula ecuatoriana (módulo 10): provincia 01-24 o 30, tercer dígito < 6.
export function cedulaValida(c) {
  if (!/^\d{10}$/.test(c)) return false;
  const prov = Number(c.slice(0, 2));
  if (!((prov >= 1 && prov <= 24) || prov === 30) || Number(c[2]) >= 6) return false;
  let suma = 0;
  for (let i = 0; i < 9; i++) { let v = Number(c[i]) * (i % 2 === 0 ? 2 : 1); if (v > 9) v -= 9; suma += v; }
  return (10 - (suma % 10)) % 10 === Number(c[9]);
}

const num = (msg = 'Debe ser un número') => z.coerce.number({ invalid_type_error: msg, required_error: msg });
const telefono = z.string().regex(/^0\d{8,9}$/, 'Debe empezar con 0 y tener 9 o 10 dígitos');
const futura = (v) => !v || new Date(v) > new Date();

export const clienteSchema = z.object({
  nombre: z.string().trim().min(1, 'El nombre es obligatorio').max(100, 'Máximo 100 caracteres'),
  correo: z.string().trim().min(1, 'El correo es obligatorio').email('Correo no válido').max(120),
  telefono,
  cedula: z.string().regex(/^\d{10}$/, 'La cédula debe tener 10 dígitos').refine(cedulaValida, 'Cédula ecuatoriana no válida'),
});

export const mesaSchema = z.object({
  numero: num().int('Debe ser entero').min(1, 'Debe ser mayor a 0'),
  capacidad: num().int('Debe ser entero').min(1, 'Mínimo 1').max(20, 'Máximo 20'),
  zona: z.string().trim().min(1, 'La zona es obligatoria').max(40, 'Máximo 40 caracteres'),
  activo: z.boolean(),
});

export const platoSchema = z.object({
  nombre: z.string().trim().min(1, 'El nombre es obligatorio').max(100, 'Máximo 100 caracteres'),
  descripcion: z.string().max(400, 'Máximo 400 caracteres').optional(),
  precio: num('El precio debe ser un número').positive('Debe ser mayor a 0')
    .refine((v) => Math.round(v * 100) === Math.round(v * 100 + 0) && /^\d+(\.\d{1,2})?$/.test(String(v)), 'Máximo 2 decimales'),
  categoria: z.string().trim().min(1, 'La categoría es obligatoria').max(40),
  destacado: z.boolean(),
  activo: z.boolean(),
});

export const reservaSchema = z.object({
  clienteId: z.string().min(1, 'Seleccione un cliente'),
  mesaId: z.string().min(1, 'Seleccione una mesa'),
  personas: num().int('Debe ser entero').min(1, 'Mínimo 1').max(12, 'Máximo 12'),
  fechaHora: z.string().min(1, 'La fecha y hora son obligatorias').refine(futura, 'No se puede reservar en el pasado'),
  estado: z.enum(['PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA']),
  notas: z.string().max(500, 'Máximo 500 caracteres').optional(),
});

export const reservaPublicaSchema = z.object({
  nombre: z.string().trim().min(1, 'El nombre es obligatorio').max(100),
  correo: z.string().trim().min(1, 'El correo es obligatorio').email('Correo no válido'),
  telefono,
  personas: num().int().min(1, 'Mínimo 1').max(12, 'Máximo 12'),
  fechaHora: z.string().min(1, 'La fecha y hora son obligatorias').refine(futura, 'No se puede reservar en el pasado'),
  mesaId: z.string().min(1, 'Seleccione una mesa'),
  notas: z.string().max(500, 'Máximo 500 caracteres').optional(),
});

export const loginSchema = z.object({
  username: z.string().trim().min(1, 'El usuario es obligatorio'),
  password: z.string().min(1, 'La clave es obligatoria'),
});
