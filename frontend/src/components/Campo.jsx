// Campo de formulario reactivo: etiqueta + control + mensaje de error por campo (del front o del back).
export default function Campo({ label, error, children }) {
  return (
    <label className="campo">
      <span>{label}</span>
      {children}
      {error && <small className="error" role="alert">{error.message}</small>}
    </label>
  );
}
