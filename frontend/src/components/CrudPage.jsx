import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { api } from '../api';
import Campo from './Campo';

/**
 * CRUD genérico dirigido por configuración: listado + formulario reactivo (React Hook Form + Zod).
 * - Guardar se deshabilita mientras haya errores.
 * - Los errores 400 del back (Bean Validation) se pintan en el campo con setError.
 * - La tabla relacionada se usa en un <select> (opciones cargadas desde la API).
 */
export default function CrudPage({ cfg, rol }) {
  const [filas, setFilas] = useState([]);
  const [opciones, setOpciones] = useState({});
  const [edicion, setEdicion] = useState(null); // null = cerrado, {} = nuevo, fila = editar
  const [aviso, setAviso] = useState('');
  const [busca, setBusca] = useState('');
  const puedeEscribir = rol === 'ADMIN' || rol === 'MESERO';

  const cargar = async () => {
    try {
      setFilas(await api(cfg.ruta + (cfg.consulta || '')));
      if (cfg.opciones) setOpciones(await cfg.opciones());
    } catch (e) { setAviso(e.mensaje); }
  };
  useEffect(() => { setEdicion(null); setAviso(''); cargar(); }, [cfg.ruta]); // eslint-disable-line

  const eliminar = async (f) => {
    if (!window.confirm(`¿Eliminar "${cfg.etiqueta(f)}"?`)) return;
    try { await api(`${cfg.ruta}/${f.id}`, { method: 'DELETE' }); setAviso(''); cargar(); }
    catch (e) { setAviso(e.mensaje); }
  };

  const visibles = filas.filter((f) => JSON.stringify(f).toLowerCase().includes(busca.toLowerCase()));

  return (
    <section>
      <header className="barra">
        <h2>{cfg.titulo}</h2>
        <input className="input buscar" placeholder="Buscar…" value={busca} onChange={(e) => setBusca(e.target.value)} />
        {puedeEscribir && <button className="btn" onClick={() => setEdicion({})}>+ Nuevo</button>}
      </header>
      {aviso && <div className="banner error">{aviso}</div>}
      <div className="tabla-wrap">
        <table>
          <thead><tr>{cfg.columnas.map((c) => <th key={c.h}>{c.h}</th>)}<th /></tr></thead>
          <tbody>
            {visibles.map((f) => (
              <tr key={f.id}>
                {cfg.columnas.map((c) => <td key={c.h}>{c.v(f)}</td>)}
                <td className="acciones">
                  {puedeEscribir && <button className="link" onClick={() => setEdicion(f)}>Editar</button>}
                  {rol === 'ADMIN' && <button className="link peligro" onClick={() => eliminar(f)}>Eliminar</button>}
                </td>
              </tr>
            ))}
            {!visibles.length && <tr><td colSpan={cfg.columnas.length + 1} className="vacio">Sin registros</td></tr>}
          </tbody>
        </table>
      </div>
      {edicion && (
        <Formulario cfg={cfg} opciones={opciones} fila={edicion}
          alCerrar={() => setEdicion(null)} alGuardar={() => { setEdicion(null); cargar(); }} />
      )}
    </section>
  );
}

function Formulario({ cfg, opciones, fila, alCerrar, alGuardar }) {
  const nuevo = !fila.id;
  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } = useForm({
    resolver: zodResolver(cfg.schema),
    mode: 'onChange',
    defaultValues: nuevo ? cfg.vacio : cfg.aForm(fila),
  });
  const [errorGeneral, setErrorGeneral] = useState('');

  const enviar = async (datos) => {
    setErrorGeneral('');
    try {
      await api(nuevo ? cfg.ruta : `${cfg.ruta}/${fila.id}`, { method: nuevo ? 'POST' : 'PUT', body: cfg.aPayload(datos) });
      alGuardar();
    } catch (e) {
      const campos = Object.entries(e.errores || {});
      campos.forEach(([campo, message]) => setError(campo, { type: 'server', message })); // error del back en el campo
      if (!campos.length) setErrorGeneral(e.mensaje); // 409 / reglas de negocio
    }
  };

  return (
    <div className="modal" onClick={alCerrar}>
      <form className="panel" onClick={(e) => e.stopPropagation()} onSubmit={handleSubmit(enviar)} noValidate>
        <h3>{nuevo ? 'Nuevo' : 'Editar'} · {cfg.singular}</h3>
        {cfg.campos.map((c) => (
          <Campo key={c.name} label={c.label} error={errors[c.name]}>
            {c.tipo === 'select' ? (
              <select className="input" {...register(c.name)}>
                <option value="">Seleccione…</option>
                {(c.fijas || opciones[c.name] || []).map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
              </select>
            ) : c.tipo === 'check' ? (
              <input type="checkbox" {...register(c.name)} />
            ) : c.tipo === 'area' ? (
              <textarea className="input" rows={3} {...register(c.name)} />
            ) : (
              <input className="input" type={c.tipo || 'text'} step={c.step} inputMode={c.inputMode} {...register(c.name)} />
            )}
          </Campo>
        ))}
        {errorGeneral && <div className="banner error">{errorGeneral}</div>}
        <div className="botones">
          <button type="button" className="btn sec" onClick={alCerrar}>Cancelar</button>
          <button className="btn" disabled={!isValid || isSubmitting}>Guardar</button>
        </div>
      </form>
    </div>
  );
}
