package edu.uio.sazonpro.mesa.controller;

import edu.uio.sazonpro.mesa.dto.MesaRequest;
import edu.uio.sazonpro.mesa.model.Mesa;
import edu.uio.sazonpro.mesa.service.MesaService;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

/**
 * Capa de presentación con un Servlet "clásico": CRUD completo de mesas.
 * Se registra en MesaServletConfig.
 *
 * GET    /api/v1/mesas          -> listar (200)
 * GET    /api/v1/mesas/{id}     -> consultar uno (200 / 404)
 * POST   /api/v1/mesas          -> crear (201 / 400 / 409 / 415)
 * PUT    /api/v1/mesas/{id}     -> actualizar (200 / 400 / 404 / 409 / 415)
 * DELETE /api/v1/mesas/{id}     -> eliminar (204 / 404 / 409)
 */
public class MesaServlet extends JsonServlet {
    private final MesaService mesaService;

    public MesaServlet(MesaService mesaService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.mesaService = mesaService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerId(request);
            if (id != null) {
                escribirJson(response, HttpServletResponse.SC_OK, mesaService.obtenerMesa(id)); // 200
                return;
            }
            // GET /api/v1/mesas?todas=true -> todas (panel) ; GET /api/v1/mesas?personas=4 -> disponibles
            List<Mesa> lista = "true".equals(request.getParameter("todas"))
                    ? mesaService.listarMesas()
                    : mesaService.listarDisponibles(leerPersonas(request));
            response.setHeader("X-Total-Mesas", String.valueOf(lista.size()));
            escribirJson(response, HttpServletResponse.SC_OK, lista); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            MesaRequest datos = leerCuerpo(request, MesaRequest.class);
            escribirCreado(request, response, mesaService.registrarMesa(datos)); // 201 + Location
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerIdObligatorio(request);
            MesaRequest datos = leerCuerpo(request, MesaRequest.class);
            escribirJson(response, HttpServletResponse.SC_OK, mesaService.actualizarMesa(id, datos)); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            exigirRol(request, "ADMIN"); // solo ADMIN elimina (403 si no)
            mesaService.eliminarMesa(leerIdObligatorio(request));
            sinContenido(response); // 204
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    // ?personas=4 -> 4 ; si no viene, 1 (todas las activas).
    private int leerPersonas(HttpServletRequest request) {
        String valor = request.getParameter("personas");
        if (valor == null || valor.isBlank()) {
            return 1;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El número de personas debe ser un número");
        }
    }
}
