import { useEffect, useState } from 'react';
import { NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { api, clearSesion, getUser, setSesion } from '../api';
import { loginSchema } from '../schemas';
import Campo from '../components/Campo';
import CrudPage from '../components/CrudPage';
import { CRUDS } from './config';

export default function Admin() {
  const [user, setUser] = useState(getUser());
  useEffect(() => {
    const salir = () => setUser(null);
    window.addEventListener('sesion-vencida', salir);
    return () => window.removeEventListener('sesion-vencida', salir);
  }, []);
  if (!user) return <Login alEntrar={setUser} />;
  return <Panel user={user} alSalir={() => { clearSesion(); setUser(null); }} />;
}

function Login({ alEntrar }) {
  const { register, handleSubmit, formState: { errors, isValid, isSubmitting } } = useForm({ resolver: zodResolver(loginSchema), mode: 'onChange', defaultValues: { username: '', password: '' } });
  const [error, setError] = useState('');
  const entrar = async (d) => {
    setError('');
    try { const r = await api('/auth/login', { method: 'POST', body: d, auth: false }); setSesion(r); alEntrar({ username: r.username, nombre: r.nombre, rol: r.rol }); }
    catch (e) { setError(e.mensaje); }
  };
  return (
    <main className="login">
      <form className="panel" onSubmit={handleSubmit(entrar)} noValidate>
        <h1>SAZÓN<span>PRO.</span></h1>
        <p className="mut">Panel de administración</p>
        <Campo label="Usuario" error={errors.username}><input className="input" autoComplete="username" {...register('username')} /></Campo>
        <Campo label="Clave" error={errors.password}><input className="input" type="password" autoComplete="current-password" {...register('password')} /></Campo>
        {error && <div className="banner error">{error}</div>}
        <button className="btn" disabled={!isValid || isSubmitting}>Ingresar</button>
        <a className="mut" href="/">← Volver al sitio público</a>
      </form>
    </main>
  );
}

function Panel({ user, alSalir }) {
  const nav = useNavigate();
  return (
    <div className="layout">
      <aside>
        <h1>SAZÓN<span>PRO.</span></h1>
        {Object.entries(CRUDS).map(([k, c]) => <NavLink key={k} to={`/admin/${k}`}>{c.titulo}</NavLink>)}
        <div className="usuario">
          <strong>{user.nombre}</strong><small>Rol: {user.rol}</small>
          <button className="btn sec" onClick={() => { alSalir(); nav('/admin'); }}>Salir</button>
        </div>
      </aside>
      <main>
        <Routes>
          {Object.entries(CRUDS).map(([k, c]) => <Route key={k} path={k} element={<CrudPage cfg={c} rol={user.rol} />} />)}
          <Route path="*" element={<Navigate to="reservas" replace />} />
        </Routes>
      </main>
    </div>
  );
}
