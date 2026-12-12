package edu.uio.sazonpro.cliente.controller;

import edu.uio.sazonpro.cliente.dto.ClienteRequest;
import edu.uio.sazonpro.cliente.model.Cliente;
import edu.uio.sazonpro.cliente.service.ClienteService;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

/**
 * Capa de presentación con un Servlet "clásico": CRUD completo de clientes.
 * Se registra en ClienteServletConfig.
 *
 * GET    /api/v1/clientes          -> listar (200)
 * GET    /api/v1/clientes/{id}     -> consultar uno (200 / 404)
 * POST   /api/v1/clientes          -> crear (201 / 400 / 409 / 415)
 * PUT    /api/v1/clientes/{id}     -> actualizar (200 / 400 / 404 / 409 / 415)
 * DELETE /api/v1/clientes/{id}     -> eliminar (204 / 404 / 409)
 */
public class ClienteServlet extends JsonServlet {
    private final ClienteService clienteService;

    public ClienteServlet(ClienteService clienteService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.clienteService = clienteService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerId(request);
            if (id == null) {
                List<Cliente> lista = clienteService.listarClientes();
                response.setHeader("X-Total-Clientes", String.valueOf(lista.size()));
                escribirJson(response, HttpServletResponse.SC_OK, lista); // 200
            } else {
                escribirJson(response, HttpServletResponse.SC_OK, clienteService.obtenerCliente(id)); // 200
            }
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            ClienteRequest datos = leerCuerpo(request, ClienteRequest.class);
            escribirCreado(request, response, clienteService.registrarCliente(datos)); // 201 + Location
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = leerIdObligatorio(request);
            ClienteRequest datos = leerCuerpo(request, ClienteRequest.class);
            escribirJson(response, HttpServletResponse.SC_OK, clienteService.actualizarCliente(id, datos)); // 200
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            exigirRol(request, "ADMIN"); // solo ADMIN elimina (403 si no)
            clienteService.eliminarCliente(leerIdObligatorio(request));
            sinContenido(response); // 204
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }
}
