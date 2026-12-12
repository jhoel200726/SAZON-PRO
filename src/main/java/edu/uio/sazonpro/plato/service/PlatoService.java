package edu.uio.sazonpro.plato.service;

import edu.uio.sazonpro.plato.dto.PlatoRequest;
import edu.uio.sazonpro.plato.model.Plato;
import edu.uio.sazonpro.plato.repository.PlatoRepository;
import edu.uio.sazonpro.shared.util.Validar;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Capa de negocio de platos: aquí viven las reglas.
 * No sabe nada de HTTP, JSON ni Servlets.
 */
@Service
public class PlatoService {
    private final PlatoRepository platoRepository;

    // Spring entrega (inyecta) la implementación del repositorio.
    public PlatoService(PlatoRepository platoRepository) {
        this.platoRepository = platoRepository;
    }

    // ---------- R: leer ----------
    public List<Plato> listarPlatos() {
        return platoRepository.findAll();
    }

    public Plato obtenerPlato(Long id) {
        return platoRepository.findById(id)
                .orElseThrow(() -> new PlatoNoEncontradoException(id));
    }

    // Solo los platos activos (carta del sitio público).
    public List<Plato> listarActivos() {
        return platoRepository.findActivos();
    }

    // ---------- C: crear ----------
    public synchronized Plato registrarPlato(PlatoRequest request) {
        Plato plato = validar(request);
        return platoRepository.save(plato);
    }

    // ---------- U: actualizar ----------
    public synchronized Plato actualizarPlato(Long id, PlatoRequest request) {
        obtenerPlato(id); // si no existe, lanza PlatoNoEncontradoException (404)
        Plato datos = validar(request);
        Plato actualizado = new Plato(id, datos.nombre(), datos.descripcion(), datos.precio(), datos.categoria(), datos.destacado(), datos.activo());
        platoRepository.update(actualizado);
        return obtenerPlato(id);
    }

    // ---------- D: eliminar ----------
    public void eliminarPlato(Long id) {
        if (!platoRepository.deleteById(id)) {
            throw new PlatoNoEncontradoException(id);
        }
    }

    // Reglas de validación compartidas por crear y actualizar.
    // Devuelve un Plato con id = null: el id lo decide la base de datos (crear)
    // o la URL (actualizar).
    private Plato validar(PlatoRequest r) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }
        String nombre = Validar.longitud(Validar.obligatorio(r.nombre(), "El nombre es obligatorio"), 100, "El nombre");
        String descripcion = Validar.longitud(Validar.opcional(r.descripcion()), 400, "La descripción");
        BigDecimal precio = Validar.precio(r.precio());
        String categoria = Validar.longitud(Validar.obligatorio(r.categoria(), "La categoría es obligatoria"), 40, "La categoría");
        Boolean destacado = Boolean.TRUE.equals(r.destacado());
        Boolean activo = r.activo() == null ? Boolean.TRUE : r.activo();
        return new Plato(null, nombre, descripcion, precio, categoria, destacado, activo);
    }
}
