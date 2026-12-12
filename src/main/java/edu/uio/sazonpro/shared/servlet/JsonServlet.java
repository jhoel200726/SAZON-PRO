package edu.uio.sazonpro.shared.servlet;

import edu.uio.sazonpro.shared.exception.ConflictoException;
import edu.uio.sazonpro.shared.exception.MedioNoSoportadoException;
import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import edu.uio.sazonpro.shared.exception.ApiError;
import edu.uio.sazonpro.shared.exception.ProhibidoException;
import edu.uio.sazonpro.shared.exception.ValidacionException;
import edu.uio.sazonpro.shared.util.ValidadorDto;

/**
 * Servlet base de todos los módulos: concentra lo que se repetía en cada Servlet
 * (leer el id de la URL, leer/escribir JSON y traducir errores a códigos HTTP).
 * Cada módulo hereda de aquí y solo implementa doGet/doPost/doPut/doDelete.
 */
public abstract class JsonServlet extends HttpServlet {
    protected final JsonMapper jsonMapper;

    protected JsonServlet(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // Extrae el id de la URL. /api/clientes -> null ; /api/clientes/5 -> 5.
    protected Long leerId(HttpServletRequest request) {
        String pathInfo = request.getPathInfo(); // la parte de la URL después de /api/<modulo>
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }
        try {
            return Long.valueOf(pathInfo.substring(1)); // quita la "/" inicial
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El id debe ser un número: " + pathInfo.substring(1));
        }
    }

    // Igual que leerId, pero el id es obligatorio (PUT y DELETE).
    protected Long leerIdObligatorio(HttpServletRequest request) {
        Long id = leerId(request);
        if (id == null) {
            throw new IllegalArgumentException("Indique el id en la URL: " + request.getRequestURI() + "/{id}");
        }
        return id;
    }

    // Lee el cuerpo JSON y lo convierte en el DTO indicado.
    protected <T> T leerCuerpo(HttpServletRequest request, Class<T> tipo) throws IOException {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.startsWith("application/json")) {
            throw new MedioNoSoportadoException(); // 415
        }
        T dto = jsonMapper.readValue(request.getInputStream(), tipo);
        ValidadorDto.validar(dto); // Bean Validation: 400 con errores por campo
        return dto;
    }

    // Defensa en profundidad (S30): además del filtro JWT, el Servlet exige el rol (equivale a SecurityContext.isUserInRole).
    protected void exigirRol(HttpServletRequest request, String rol) {
        if (!request.isUserInRole(rol)) {
            throw new ProhibidoException("Se requiere rol " + rol);
        }
    }

    // Traduce cada tipo de error a su código HTTP y responde ApiError (un solo lugar para todos los módulos).
    protected void responderError(HttpServletResponse response, RuntimeException e) throws IOException {
        if (e instanceof ValidacionException v) {
            escribirJson(response, 400, new ApiError(400, "Bad Request", "Datos inválidos", v.getErrores(), java.time.LocalDateTime.now()));
        } else if (e instanceof ProhibidoException) {
            escribirError(response, HttpServletResponse.SC_FORBIDDEN, e.getMessage()); // 403
        } else if (e instanceof RecursoNoEncontradoException) {
            escribirError(response, HttpServletResponse.SC_NOT_FOUND, e.getMessage()); // 404
        } else if (e instanceof ConflictoException) {
            escribirError(response, HttpServletResponse.SC_CONFLICT, e.getMessage()); // 409
        } else if (e instanceof MedioNoSoportadoException) {
            escribirError(response, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, e.getMessage()); // 415
        } else if (e instanceof JacksonException) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, "El JSON enviado no es válido"); // 400
        } else if (e instanceof IllegalArgumentException) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage()); // 400
        } else {
            log("Error inesperado", e);
            escribirError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error interno del servidor. Revise que MySQL esté encendido.");
        }
    }

    protected void escribirJson(HttpServletResponse response, int codigo, Object contenido) throws IOException {
        response.setStatus(codigo);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        jsonMapper.writeValue(response.getOutputStream(), contenido);
    }

    // 201 + cabecera Location apuntando al recurso creado.
    @SuppressWarnings("unchecked")
    protected void escribirCreado(HttpServletRequest request, HttpServletResponse response, Object creado) throws IOException {
        Object id = jsonMapper.convertValue(creado, Map.class).get("id");
        response.setHeader("Location", request.getContextPath() + request.getServletPath() + "/" + id);
        escribirJson(response, HttpServletResponse.SC_CREATED, creado);
    }

    protected void escribirError(HttpServletResponse response, int codigo, String mensaje) throws IOException {
        String texto = switch (codigo) {
            case 400 -> "Bad Request"; case 401 -> "Unauthorized"; case 403 -> "Forbidden"; case 404 -> "Not Found";
            case 409 -> "Conflict"; case 415 -> "Unsupported Media Type"; default -> "Error";
        };
        escribirJson(response, codigo, ApiError.de(codigo, texto, mensaje));
    }

    protected void sinContenido(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
    }
}
