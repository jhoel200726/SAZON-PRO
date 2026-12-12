import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { api } from '../api';
import { reservaPublicaSchema } from '../schemas';
import Campo from '../components/Campo';

export default function Sitio() {
  const [platos, setPlatos] = useState([]);
  const [cat, setCat] = useState('Todos');
  useEffect(() => { api('/platos', { auth: false }).then(setPlatos).catch(() => {}); }, []);
  const cats = ['Todos', ...new Set(platos.map((p) => p.categoria))];
  const lista = platos.filter((p) => cat === 'Todos' || p.categoria === cat);
  return (
    <div className="sitio">
      <nav><strong>SAZÓN<span>PRO.</span></strong><div><a href="#carta">Carta</a><a href="#reservar">Reservar</a><Link to="/admin">Ingresar</Link></div></nav>
      <header className="hero"><h1>Cocina de autor,<br /><span>reserva tu mesa</span></h1><p>Martes a domingo · 12:00 a 23:00 · cada reserva dura 90 minutos</p><a className="btn" href="#reservar">Reservar mesa</a></header>
      <section id="carta"><h2>Nuestra carta</h2>
        <div className="tabs">{cats.map((c) => <button key={c} className={c === cat ? 'tab on' : 'tab'} onClick={() => setCat(c)}>{c}</button>)}</div>
        <div className="platos">{lista.map((p) => (
          <article key={p.id} className="plato"><div><h3>{p.nombre}{p.destacado && <em> ★</em>}</h3><p>{p.descripcion}</p></div><b>${Number(p.precio).toFixed(2)}</b></article>
        ))}</div>
      </section>
      <section id="reservar"><h2>Reserva tu mesa</h2><FormReserva /></section>
      <footer>Proyecto académico · Lenguaje de Programación 2</footer>
    </div>
  );
}

function FormReserva() {
  const { register, handleSubmit, watch, reset, setError, formState: { errors, isValid, isSubmitting } } = useForm({
    resolver: zodResolver(reservaPublicaSchema), mode: 'onChange',
    defaultValues: { nombre: '', correo: '', telefono: '', personas: 2, fechaHora: '', mesaId: '', notas: '' },
  });
  const [mesas, setMesas] = useState([]);
  const [ok, setOk] = useState(null);
  const [errorGeneral, setErrorGeneral] = useState('');
  const personas = Number(watch('personas')) || 1;
  useEffect(() => { api(`/mesas?personas=${personas}`, { auth: false }).then(setMesas).catch(() => setMesas([])); }, [personas]);

  const enviar = async (d) => {
    setErrorGeneral(''); setOk(null);
    try {
      const r = await api('/reservas/publica', { method: 'POST', auth: false, body: { ...d, mesaId: Number(d.mesaId), notas: d.notas || '' } });
      setOk(r); reset();
    } catch (e) {
      Object.entries(e.errores || {}).forEach(([c, message]) => setError(c, { type: 'server', message }));
      if (!Object.keys(e.errores || {}).length) setErrorGeneral(e.mensaje);
    }
  };
  return (
    <form className="panel" onSubmit={handleSubmit(enviar)} noValidate>
      <div className="grid2">
        <Campo label="Nombre" error={errors.nombre}><input className="input" {...register('nombre')} /></Campo>
        <Campo label="Correo" error={errors.correo}><input className="input" type="email" {...register('correo')} /></Campo>
        <Campo label="Teléfono (09XXXXXXXX)" error={errors.telefono}><input className="input" inputMode="numeric" {...register('telefono')} /></Campo>
        <Campo label="Personas" error={errors.personas}><input className="input" type="number" {...register('personas')} /></Campo>
        <Campo label="Fecha y hora" error={errors.fechaHora}><input className="input" type="datetime-local" {...register('fechaHora')} /></Campo>
        <Campo label="Mesa" error={errors.mesaId}>
          <select className="input" {...register('mesaId')}><option value="">Seleccione…</option>
            {mesas.map((m) => <option key={m.id} value={m.id}>Mesa {m.numero} · {m.zona} ({m.capacidad} pers.)</option>)}</select>
        </Campo>
      </div>
      <Campo label="Notas (opcional)" error={errors.notas}><textarea className="input" rows={2} {...register('notas')} /></Campo>
      {errorGeneral && <div className="banner error">{errorGeneral}</div>}
      {ok && <div className="banner ok">¡Reserva registrada! Mesa {ok.mesaNumero} · código <b>{ok.codigo}</b>. Queda PENDIENTE de confirmación.</div>}
      <button className="btn" disabled={!isValid || isSubmitting}>Reservar</button>
    </form>
  );
}
