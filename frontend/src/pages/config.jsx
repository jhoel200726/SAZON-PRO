import { api } from '../api';
import { clienteSchema, mesaSchema, platoSchema, reservaSchema } from '../schemas';

const fecha = (s) => (s ? new Date(s).toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' }) : '');
const si = (b) => (b ? 'Sí' : 'No');

export const CRUDS = {
  reservas: {
    ruta: '/reservas', titulo: 'Reservas', singular: 'reserva', schema: reservaSchema,
    etiqueta: (f) => f.codigo || `#${f.id}`,
    columnas: [
      { h: 'Código', v: (f) => f.codigo }, { h: 'Fecha', v: (f) => fecha(f.fechaHora) },
      { h: 'Cliente', v: (f) => f.clienteNombre }, { h: 'Mesa', v: (f) => f.mesaNumero },
      { h: 'Personas', v: (f) => f.personas }, { h: 'Estado', v: (f) => <span className={`chip ${f.estado}`}>{f.estado}</span> },
      { h: 'Origen', v: (f) => <span className={`chip ${f.origen}`}>{f.origen}</span> },
    ],
    // Tablas relacionadas usadas en <select>
    opciones: async () => ({
      clienteId: (await api('/clientes')).map((c) => ({ value: String(c.id), label: `${c.nombre} · ${c.correo}` })),
      mesaId: (await api('/mesas?todas=true')).map((m) => ({ value: String(m.id), label: `Mesa ${m.numero} · ${m.zona} (${m.capacidad} pers.)${m.activo ? '' : ' · inactiva'}` })),
    }),
    campos: [
      { name: 'clienteId', label: 'Cliente', tipo: 'select' }, { name: 'mesaId', label: 'Mesa', tipo: 'select' },
      { name: 'personas', label: 'Personas', tipo: 'number' }, { name: 'fechaHora', label: 'Fecha y hora', tipo: 'datetime-local' },
      { name: 'estado', label: 'Estado', tipo: 'select', fijas: ['PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA'].map((e) => ({ value: e, label: e })) },
      { name: 'notas', label: 'Notas', tipo: 'area' },
    ],
    vacio: { clienteId: '', mesaId: '', personas: 2, fechaHora: '', estado: 'PENDIENTE', notas: '' },
    aForm: (f) => ({ clienteId: String(f.clienteId), mesaId: String(f.mesaId), personas: f.personas, fechaHora: (f.fechaHora || '').slice(0, 16), estado: f.estado, notas: f.notas || '' }),
    aPayload: (d) => ({ ...d, clienteId: Number(d.clienteId), mesaId: Number(d.mesaId), notas: d.notas || '' }),
  },
  clientes: {
    ruta: '/clientes', titulo: 'Clientes', singular: 'cliente', schema: clienteSchema, etiqueta: (f) => f.nombre,
    columnas: [{ h: 'Nombre', v: (f) => f.nombre }, { h: 'Correo', v: (f) => f.correo }, { h: 'Teléfono', v: (f) => f.telefono }, { h: 'Cédula', v: (f) => f.cedula || '—' }],
    campos: [
      { name: 'nombre', label: 'Nombre' }, { name: 'correo', label: 'Correo', tipo: 'email' },
      { name: 'telefono', label: 'Teléfono (09XXXXXXXX)', inputMode: 'numeric' }, { name: 'cedula', label: 'Cédula (10 dígitos)', inputMode: 'numeric' },
    ],
    vacio: { nombre: '', correo: '', telefono: '', cedula: '' },
    aForm: (f) => ({ nombre: f.nombre, correo: f.correo, telefono: f.telefono, cedula: f.cedula || '' }),
    aPayload: (d) => d,
  },
  mesas: {
    ruta: '/mesas', consulta: '?todas=true', titulo: 'Mesas', singular: 'mesa', schema: mesaSchema, etiqueta: (f) => `Mesa ${f.numero}`,
    columnas: [{ h: 'Número', v: (f) => f.numero }, { h: 'Capacidad', v: (f) => f.capacidad }, { h: 'Zona', v: (f) => f.zona }, { h: 'Activa', v: (f) => si(f.activo) }],
    campos: [{ name: 'numero', label: 'Número', tipo: 'number' }, { name: 'capacidad', label: 'Capacidad', tipo: 'number' }, { name: 'zona', label: 'Zona' }, { name: 'activo', label: 'Activa', tipo: 'check' }],
    vacio: { numero: '', capacidad: 4, zona: '', activo: true },
    aForm: (f) => ({ numero: f.numero, capacidad: f.capacidad, zona: f.zona, activo: !!f.activo }),
    aPayload: (d) => d,
  },
  platos: {
    ruta: '/platos', consulta: '?todos=true', titulo: 'Platos (carta)', singular: 'plato', schema: platoSchema, etiqueta: (f) => f.nombre,
    columnas: [{ h: 'Nombre', v: (f) => f.nombre }, { h: 'Categoría', v: (f) => f.categoria }, { h: 'Precio', v: (f) => `$${Number(f.precio).toFixed(2)}` }, { h: 'Destacado', v: (f) => si(f.destacado) }, { h: 'Activo', v: (f) => si(f.activo) }],
    campos: [
      { name: 'nombre', label: 'Nombre' }, { name: 'categoria', label: 'Categoría' }, { name: 'precio', label: 'Precio (USD)', tipo: 'number', step: '0.01' },
      { name: 'descripcion', label: 'Descripción', tipo: 'area' }, { name: 'destacado', label: 'Destacado', tipo: 'check' }, { name: 'activo', label: 'Activo', tipo: 'check' },
    ],
    vacio: { nombre: '', categoria: '', precio: '', descripcion: '', destacado: false, activo: true },
    aForm: (f) => ({ nombre: f.nombre, categoria: f.categoria, precio: f.precio, descripcion: f.descripcion || '', destacado: !!f.destacado, activo: !!f.activo }),
    aPayload: (d) => ({ ...d, descripcion: d.descripcion || '' }),
  },
};
