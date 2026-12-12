package edu.uio.sazonpro.plato.repository;

import edu.uio.sazonpro.plato.model.Plato;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de platos (CRUD + consultas de apoyo).
 */
public interface PlatoRepository {
    List<Plato> findAll();                    // R: leer todos
    Optional<Plato> findById(Long id);        // R: leer uno
    List<Plato> findActivos();                           // apoyo: carta pública
    Plato save(Plato plato);            // C: insertar
    boolean update(Plato plato);         // U: actualizar (¿existía?)
    boolean deleteById(Long id);                 // D: borrar (¿existía?)
}
