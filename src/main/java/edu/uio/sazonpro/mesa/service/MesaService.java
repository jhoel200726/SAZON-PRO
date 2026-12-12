package edu.uio.sazonpro.mesa.service;

import edu.uio.sazonpro.mesa.dto.MesaRequest;
import edu.uio.sazonpro.mesa.model.Mesa;
import edu.uio.sazonpro.mesa.repository.MesaRepository;
import edu.uio.sazonpro.shared.exception.ConflictoException;
import edu.uio.sazonpro.shared.util.Validar;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Capa de negocio de mesas: aquí viven las reglas.
 * No sabe nada de HTTP, JSON ni Servlets.
 */
@Service
public class MesaService {
    private final MesaRepository mesaRepository;

    // Spring entrega (inyecta) la implementación del repositorio.
    public MesaService(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    // ---------- R: leer ----------
    public List<Mesa> listarMesas() {
        return mesaRepository.findAll();
    }

    public Mesa obtenerMesa(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new MesaNoEncontradaException(id));
    }

    // Mesas activas donde entra el grupo (formulario público de reservas).
    public List<Mesa> listarDisponibles(int personas) {
        return mesaRepository.findDisponibles(Math.max(personas, 1));
    }

    // ---------- C: crear ----------
    public synchronized Mesa registrarMesa(MesaRequest request) {
        Mesa mesa = validar(request);
        if (mesaRepository.existsByNumero(mesa.numero())) {
            throw new ConflictoException("Ya existe una mesa con ese número");
        }
        return mesaRepository.save(mesa);
    }

    // ---------- U: actualizar ----------
    public synchronized Mesa actualizarMesa(Long id, MesaRequest request) {
        obtenerMesa(id); // si no existe, lanza MesaNoEncontradaException (404)
        Mesa datos = validar(request);
        if (mesaRepository.existsByNumeroAndIdNot(datos.numero(), id)) {
            throw new ConflictoException("Ya existe una mesa con ese número");
        }
        Mesa actualizado = new Mesa(id, datos.numero(), datos.capacidad(), datos.zona(), datos.activo());
        mesaRepository.update(actualizado);
        return obtenerMesa(id);
    }

    // ---------- D: eliminar ----------
    public void eliminarMesa(Long id) {
        if (!mesaRepository.deleteById(id)) {
            throw new MesaNoEncontradaException(id);
        }
    }

    // Reglas de validación compartidas por crear y actualizar.
    // Devuelve una Mesa con id = null: el id lo decide la base de datos (crear)
    // o la URL (actualizar).
    private Mesa validar(MesaRequest r) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }
        Integer numero = Validar.entero(r.numero(), 1, 999, "El número de mesa");
        Integer capacidad = Validar.entero(r.capacidad(), 1, 20, "La capacidad");
        String zona = Validar.longitud(Validar.obligatorio(r.zona(), "La zona es obligatoria"), 40, "La zona");
        Boolean activo = r.activo() == null ? Boolean.TRUE : r.activo();
        return new Mesa(null, numero, capacidad, zona, activo);
    }
}
