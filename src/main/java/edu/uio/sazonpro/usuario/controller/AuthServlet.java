package edu.uio.sazonpro.usuario.controller;

import edu.uio.sazonpro.shared.security.JwtService.Sesion;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import edu.uio.sazonpro.usuario.dto.LoginRequest;
import edu.uio.sazonpro.usuario.model.Usuario;
import edu.uio.sazonpro.usuario.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * Login con JWT (sin sesión de servidor).
 * POST /api/v1/auth/login  -> 200 {token, username, nombre, rol} / 400 / 401
 * GET  /api/v1/auth/sesion -> 200 usuario del token / 401
 * POST /api/v1/auth/logout -> 204 (el front descarta el token)
 */
public class AuthServlet extends JsonServlet {
    private final AuthService authService;

    public AuthServlet(AuthService authService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.authService = authService;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("/logout".equals(request.getPathInfo())) {
                sinContenido(response);
                return;
            }
            if (!"/login".equals(request.getPathInfo())) {
                escribirError(response, 404, "Ruta no encontrada");
                return;
            }
            LoginRequest datos = leerCuerpo(request, LoginRequest.class);
            Optional<Usuario> u = authService.autenticar(datos.username(), datos.password());
            if (u.isEmpty()) {
                escribirError(response, 401, "Credenciales incorrectas");
                return;
            }
            escribirJson(response, 200, Map.of("token", authService.emitirToken(u.get()), "username", u.get().getUsername(),
                    "nombre", u.get().getNombreCompleto(), "rol", u.get().getRol()));
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Sesion s = (Sesion) request.getAttribute("sesion"); // lo puso JwtFilter
        if (s == null) {
            escribirError(response, 401, "Debe iniciar sesión");
            return;
        }
        escribirJson(response, 200, Map.of("username", s.username(), "nombre", s.nombre(), "rol", s.rol()));
    }
}
