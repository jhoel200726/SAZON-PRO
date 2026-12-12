package edu.uio.sazonpro.cliente.service;

import edu.uio.sazonpro.cliente.dto.ClienteRequest;
import edu.uio.sazonpro.cliente.model.Cliente;
import edu.uio.sazonpro.cliente.repository.ClienteRepository;
import edu.uio.sazonpro.shared.exception.ConflictoException;
import edu.uio.sazonpro.shared.util.Validar;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Capa de negocio de clientes: aquí viven las reglas.
 * No sabe nada de HTTP, JSON ni Servlets.
 */
@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;

    // Spring entrega (inyecta) la implementación del repositorio.
    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // ---------- R: leer ----------
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    public Cliente obtenerCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException(id));
    }

    // Usado por la reserva pública: si el correo ya existe se reutiliza ese cliente.
    public synchronized Cliente registrarOReutilizar(ClienteRequest request) {
        Cliente datos = validar(request, false);
        return clienteRepository.findByCorreo(datos.correo())
                .orElseGet(() -> clienteRepository.save(datos));
    }

    // ---------- C: crear ----------
    public synchronized Cliente registrarCliente(ClienteRequest request) {
        Cliente cliente = validar(request, true);
        verificarCedula(cliente.cedula(), null);
        if (clienteRepository.existsByCorreo(cliente.correo())) {
            throw new ConflictoException("Ya existe un cliente con ese correo");
        }
        return clienteRepository.save(cliente);
    }

    // ---------- U: actualizar ----------
    public synchronized Cliente actualizarCliente(Long id, ClienteRequest request) {
        obtenerCliente(id); // si no existe, lanza ClienteNoEncontradoException (404)
        Cliente datos = validar(request, true);
        verificarCedula(datos.cedula(), id);
        if (clienteRepository.existsByCorreoAndIdNot(datos.correo(), id)) {
            throw new ConflictoException("Ya existe un cliente con ese correo");
        }
        Cliente actualizado = new Cliente(id, datos.nombre(), datos.correo(), datos.telefono(), datos.cedula());
        clienteRepository.update(actualizado);
        return obtenerCliente(id);
    }

    // ---------- D: eliminar ----------
    public void eliminarCliente(Long id) {
        if (!clienteRepository.deleteById(id)) {
            throw new ClienteNoEncontradoException(id);
        }
    }

    // Reglas de validación compartidas por crear y actualizar.
    // Devuelve un Cliente con id = null: el id lo decide la base de datos (crear)
    // o la URL (actualizar).
    private Cliente validar(ClienteRequest r, boolean cedulaObligatoria) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }
        String nombre = Validar.longitud(Validar.obligatorio(r.nombre(), "El nombre es obligatorio"), 100, "El nombre");
        String correo = Validar.longitud(Validar.correo(r.correo(), true), 120, "El correo");
        String telefono = Validar.telefono(r.telefono(), true);
        String cedula = Validar.cedula(r.cedula()); // valida con el algoritmo módulo 10
        if (cedula.isEmpty()) {
            if (cedulaObligatoria) {
                throw new IllegalArgumentException("La cédula es obligatoria");
            }
            cedula = null;
        }
        return new Cliente(null, nombre, correo, telefono, cedula);
    }

    // La cédula no puede repetirse entre clientes (idActual = null al crear).
    private void verificarCedula(String cedula, Long idActual) {
        if (cedula == null) {
            return;
        }
        boolean repetida = idActual == null
                ? clienteRepository.existsByCedula(cedula)
                : clienteRepository.existsByCedulaAndIdNot(cedula, idActual);
        if (repetida) {
            throw new ConflictoException("Ya existe un cliente con esa cédula");
        }
    }
}
