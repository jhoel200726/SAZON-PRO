package edu.uio.sazonpro.cliente.repository;

import edu.uio.sazonpro.cliente.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de clientes (CRUD + consultas de apoyo).
 */
public interface ClienteRepository {
    List<Cliente> findAll();                    // R: leer todos
    Optional<Cliente> findById(Long id);        // R: leer uno
    boolean existsByCorreo(String correo);                      // apoyo: ¿ya existe?
    boolean existsByCorreoAndIdNot(String correo, Long id);      // apoyo: ¿lo tiene OTRO registro?
    Optional<Cliente> findByCorreo(String correo);          // apoyo: reserva pública
    Cliente save(Cliente cliente);            // C: insertar
    boolean update(Cliente cliente);         // U: actualizar (¿existía?)
    boolean deleteById(Long id);
    boolean existsByCedula(String cedula);                   // apoyo: ¿cédula ya registrada?
    boolean existsByCedulaAndIdNot(String cedula, Long id);  // apoyo: ¿la tiene OTRO cliente?                 // D: borrar (¿existía?)
}
