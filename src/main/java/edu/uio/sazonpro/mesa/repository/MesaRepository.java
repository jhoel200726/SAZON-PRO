package edu.uio.sazonpro.mesa.repository;

import edu.uio.sazonpro.mesa.model.Mesa;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de mesas (CRUD + consultas de apoyo).
 */
public interface MesaRepository {
    List<Mesa> findAll();                    // R: leer todos
    Optional<Mesa> findById(Long id);        // R: leer uno
    boolean existsByNumero(Integer numero);                      // apoyo: ¿ya existe?
    boolean existsByNumeroAndIdNot(Integer numero, Long id);      // apoyo: ¿lo tiene OTRO registro?
    List<Mesa> findDisponibles(int personas);            // apoyo: activas con capacidad suficiente
    Mesa save(Mesa mesa);            // C: insertar
    boolean update(Mesa mesa);         // U: actualizar (¿existía?)
    boolean deleteById(Long id);                 // D: borrar (¿existía?)
}
