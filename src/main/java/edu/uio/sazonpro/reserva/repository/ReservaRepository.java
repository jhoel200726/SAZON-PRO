package edu.uio.sazonpro.reserva.repository;

import edu.uio.sazonpro.reserva.model.Reserva;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de reservas (CRUD + consultas de apoyo).
 */
public interface ReservaRepository {
    List<Reserva> findAll();                    // R: leer todos
    Optional<Reserva> findById(Long id);        // R: leer uno
    Optional<Reserva> findByCodigo(String codigo); // consulta del sistema externo
    boolean existeCruce(Long mesaId, LocalDateTime inicio, LocalDateTime fin, Long excluirId); // apoyo: ¿mesa ocupada?
    Reserva save(Reserva reserva);            // C: insertar
    boolean update(Reserva reserva);         // U: actualizar (¿existía?)
    boolean deleteById(Long id);                 // D: borrar (¿existía?)
}
