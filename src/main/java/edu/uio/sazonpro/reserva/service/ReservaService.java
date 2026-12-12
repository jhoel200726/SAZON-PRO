package edu.uio.sazonpro.reserva.service;

import edu.uio.sazonpro.cliente.dto.ClienteRequest;
import edu.uio.sazonpro.cliente.model.Cliente;
import edu.uio.sazonpro.cliente.service.ClienteService;
import edu.uio.sazonpro.mesa.model.Mesa;
import edu.uio.sazonpro.mesa.service.MesaService;
import edu.uio.sazonpro.reserva.dto.ReservaPublicaRequest;
import edu.uio.sazonpro.reserva.dto.ReservaRequest;
import edu.uio.sazonpro.reserva.model.EstadoReserva;
import edu.uio.sazonpro.reserva.model.Reserva;
import edu.uio.sazonpro.reserva.repository.ReservaRepository;
import edu.uio.sazonpro.shared.exception.ConflictoException;
import edu.uio.sazonpro.shared.util.Validar;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Capa de negocio de reservas. Reglas del restaurante:
 * - Abre de martes a domingo, de 12:00 a 23:00 (los lunes está cerrado).
 * - Cada reserva ocupa la mesa 90 minutos y debe terminar antes del cierre.
 * - La mesa debe estar activa y admitir el número de personas.
 * - Una mesa no puede tener dos reservas activas (PENDIENTE/CONFIRMADA) que se crucen.
 */
@Service
public class ReservaService {
    public static final int DURACION_MINUTOS = 90;
    private static final LocalTime APERTURA = LocalTime.of(12, 0);
    private static final LocalTime CIERRE = LocalTime.of(23, 0);

    private final ReservaRepository reservaRepository;
    private final ClienteService clienteService;
    private final MesaService mesaService;

    public ReservaService(ReservaRepository reservaRepository, ClienteService clienteService,
                          MesaService mesaService) {
        this.reservaRepository = reservaRepository;
        this.clienteService = clienteService;
        this.mesaService = mesaService;
    }

    // ---------- R: leer ----------
    public List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    public Reserva obtenerReserva(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ReservaNoEncontradaException(id));
    }

    // ---------- C: crear (panel) ----------
    public synchronized Reserva registrarReserva(ReservaRequest request) {
        return reservaRepository.save(validar(request, null));
    }

    // ---------- C: crear (sitio público) ----------
    // Primero comprueba las reglas de la reserva; solo si se cumplen registra al cliente
    // (o reutiliza el existente por correo) y guarda la reserva como PENDIENTE.
    public synchronized Reserva registrarReservaPublica(ReservaPublicaRequest r) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos de la reserva son obligatorios");
        }
        ReservaRequest datos = new ReservaRequest(r.fechaHora(), r.personas(), r.notas(),
                EstadoReserva.PENDIENTE.name(), null, r.mesaId());
        armar(datos, null, null); // si algo no cumple, lanza la excepción y no se crea el cliente
        Cliente cliente = clienteService.registrarOReutilizar(
                new ClienteRequest(r.nombre(), r.correo(), r.telefono(), null));
        return reservaRepository.save(armar(datos, null, cliente));
    }

    // ---------- C: crear (sistema externo por SOAP) ----------
    // Mismas reglas que el panel; solo cambia el origen guardado.
    public synchronized Reserva registrarReservaExterna(ReservaRequest request) {
        Reserva r = validar(request, null);
        return reservaRepository.save(new Reserva(null, r.fechaHora(), r.personas(), r.notas(), r.estado(),
                r.clienteId(), r.clienteNombre(), r.mesaId(), r.mesaNumero(), null, "SOAP"));
    }

    // ---------- R: consultar por código (SOAP) ----------
    public Reserva obtenerPorCodigo(String codigo) {
        return reservaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe una reserva con el código " + codigo));
    }

    // ---------- U: actualizar ----------
    public synchronized Reserva actualizarReserva(Long id, ReservaRequest request) {
        obtenerReserva(id); // si no existe, lanza ReservaNoEncontradaException (404)
        reservaRepository.update(validar(request, id));
        return obtenerReserva(id);
    }

    // ---------- D: eliminar ----------
    public void eliminarReserva(Long id) {
        if (!reservaRepository.deleteById(id)) {
            throw new ReservaNoEncontradaException(id);
        }
    }

    // Reglas compartidas por crear (id = null) y actualizar (id de la URL).
    private Reserva validar(ReservaRequest r, Long id) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos de la reserva son obligatorios");
        }
        // Si no existe, ClienteService lanza ClienteNoEncontradoException (404).
        Cliente cliente = clienteService.obtenerCliente(Validar.id(r.clienteId(), "un cliente"));
        return armar(r, id, cliente);
    }

    // Comprueba las reglas del restaurante y arma la reserva.
    // Con cliente = null solo valida (se usa antes de registrar al cliente del sitio público).
    private Reserva armar(ReservaRequest r, Long id, Cliente cliente) {
        LocalDateTime inicio = r.fechaHora();
        if (inicio == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }
        int personas = Validar.entero(r.personas(), 1, 12, "El número de personas");
        String notas = Validar.longitud(Validar.opcional(r.notas()), 500, "Las notas");
        EstadoReserva estado = EstadoReserva.desde(r.estado());
        // Si no existe, MesaService lanza MesaNoEncontradaException (404).
        Mesa mesa = mesaService.obtenerMesa(Validar.id(r.mesaId(), "una mesa"));

        if (estado.ocupaMesa()) {
            if (id == null && inicio.isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("No se puede reservar en una fecha pasada");
            }
            if (!Boolean.TRUE.equals(mesa.activo())) {
                throw new ConflictoException("La mesa " + mesa.numero() + " no está disponible");
            }
            if (personas > mesa.capacidad()) {
                throw new IllegalArgumentException("La mesa " + mesa.numero() + " admite máximo "
                        + mesa.capacidad() + " personas");
            }
            LocalDateTime fin = inicio.plusMinutes(DURACION_MINUTOS);
            if (inicio.getDayOfWeek() == DayOfWeek.MONDAY) {
                throw new IllegalArgumentException("Los lunes el restaurante permanece cerrado");
            }
            if (inicio.toLocalTime().isBefore(APERTURA) || fin.toLocalTime().isAfter(CIERRE)
                    || !fin.toLocalDate().equals(inicio.toLocalDate())) {
                throw new IllegalArgumentException(
                        "Horario de atención: 12:00 a 23:00 (cada reserva dura 90 minutos)");
            }
            if (reservaRepository.existeCruce(mesa.id(), inicio, fin, id)) {
                throw new ConflictoException("La mesa " + mesa.numero()
                        + " ya está reservada en ese horario. Elija otra hora u otra mesa.");
            }
        }
        if (cliente == null) {
            return null;
        }
        return new Reserva(id, inicio, personas, notas, estado.name(),
                cliente.id(), cliente.nombre(), mesa.id(), mesa.numero(), null, "WEB");
    }
}
