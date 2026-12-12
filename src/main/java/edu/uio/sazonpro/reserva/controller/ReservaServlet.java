package edu.uio.sazonpro.reserva.controller;

import edu.uio.sazonpro.reserva.dto.ReservaPublicaRequest;
import edu.uio.sazonpro.reserva.dto.ReservaRequest;
import edu.uio.sazonpro.reserva.model.Reserva;
import edu.uio.sazonpro.reserva.service.ReservaService;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

/**
 * Capa de presentación con un Servlet "clásico": CRUD de reservas.
 * Se registra en ReservaServletConfig.
 *
 * GET    /api/v1/reservas            -> listar (200)
 * GET    /api/v1/reservas/{id}       -> consultar una (200 / 404)
 * POST   /api/v1/reservas            -> crear desde el panel (201 / 400 / 404 / 409 / 415)
 * POST   /api/v1/reservas/publica    -> crear desde el sitio público, sin login (201 / 400 / 409)
 * PUT    /api/v1/reservas/{id}       -> actualizar, incluido el estado (200 / 400 / 404 / 409)
 * DELETE /api/v1/reservas/{id}       -> eliminar (204 / 404)
 */
public class ReservaServlet extends JsonServlet {
    private final ReservaService reservaService;

    public ReservaServlet(ReservaService reservaService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.reservaService = reservaService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerId(request);
            if (id == null) {
                List<Reserva> lista = reservaService.listarReservas();
                response.setHeader("X-Total-Reservas", String.valueOf(lista.size()));
                escribirJson(response, HttpServletResponse.SC_OK, lista); // 200
            } else {
                escribirJson(response, HttpServletResponse.SC_OK, reservaService.obtenerReserva(id)); // 200
            }
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Reserva creada;
            if ("/publica".equals(request.getPathInfo())) {
                creada = reservaService.registrarReservaPublica(leerCuerpo(request, ReservaPublicaRequest.class));
            } else {
                creada = reservaService.registrarReserva(leerCuerpo(request, ReservaRequest.class));
            }
            escribirCreado(request, response, creada); // 201 + Location
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerIdObligatorio(request);
            ReservaRequest datos = leerCuerpo(request, ReservaRequest.class);
            escribirJson(response, HttpServletResponse.SC_OK, reservaService.actualizarReserva(id, datos)); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            exigirRol(request, "ADMIN"); // solo ADMIN elimina (403 si no)
            reservaService.eliminarReserva(leerIdObligatorio(request));
            sinContenido(response); // 204
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }
}
