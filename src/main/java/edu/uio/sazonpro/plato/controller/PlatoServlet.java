package edu.uio.sazonpro.plato.controller;

import edu.uio.sazonpro.plato.dto.PlatoRequest;
import edu.uio.sazonpro.plato.model.Plato;
import edu.uio.sazonpro.plato.service.PlatoService;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

/**
 * Capa de presentación con un Servlet "clásico": CRUD completo de platos.
 * Se registra en PlatoServletConfig.
 *
 * GET    /api/v1/platos          -> listar (200)
 * GET    /api/v1/platos/{id}     -> consultar uno (200 / 404)
 * POST   /api/v1/platos          -> crear (201 / 400 / 409 / 415)
 * PUT    /api/v1/platos/{id}     -> actualizar (200 / 400 / 404 / 409 / 415)
 * DELETE /api/v1/platos/{id}     -> eliminar (204 / 404 / 409)
 */
public class PlatoServlet extends JsonServlet {
    private final PlatoService platoService;

    public PlatoServlet(PlatoService platoService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.platoService = platoService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerId(request);
            if (id != null) {
                escribirJson(response, HttpServletResponse.SC_OK, platoService.obtenerPlato(id)); // 200
                return;
            }
            // GET /api/v1/platos?todos=true -> todos (panel) ; GET /api/v1/platos -> solo activos (carta)
            List<Plato> lista = "true".equals(request.getParameter("todos"))
                    ? platoService.listarPlatos()
                    : platoService.listarActivos();
            response.setHeader("X-Total-Platos", String.valueOf(lista.size()));
            escribirJson(response, HttpServletResponse.SC_OK, lista); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            PlatoRequest datos = leerCuerpo(request, PlatoRequest.class);
            escribirCreado(request, response, platoService.registrarPlato(datos)); // 201 + Location
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerIdObligatorio(request);
            PlatoRequest datos = leerCuerpo(request, PlatoRequest.class);
            escribirJson(response, HttpServletResponse.SC_OK, platoService.actualizarPlato(id, datos)); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            exigirRol(request, "ADMIN"); // solo ADMIN elimina (403 si no)
            platoService.eliminarPlato(leerIdObligatorio(request));
            sinContenido(response); // 204
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }
}
