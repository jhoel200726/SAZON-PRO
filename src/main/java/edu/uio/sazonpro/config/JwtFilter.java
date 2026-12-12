package edu.uio.sazonpro.config;

import edu.uio.sazonpro.shared.exception.ApiError;
import edu.uio.sazonpro.shared.security.JwtService;
import edu.uio.sazonpro.shared.security.JwtService.Sesion;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.security.Principal;
import java.util.Optional;

/**
 * Seguridad de la API (equivale al security-constraint de web.xml, sesión S30):
 *  - sin token o token inválido -> 401 (no sé quién eres)
 *  - token válido pero rol insuficiente -> 403 (sé quién eres, no puedes)
 * Política: GET = cualquier rol; POST/PUT = ADMIN o MESERO; DELETE = ADMIN.
 */
public class JwtFilter implements Filter {
    private final JwtService jwt;
    private final JsonMapper json;

    public JwtFilter(JwtService jwt, JsonMapper json) {
        this.jwt = jwt;
        this.json = json;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        if (esPublica(request)) {
            chain.doFilter(req, res);
            return;
        }
        String cab = request.getHeader("Authorization");
        if (cab == null || !cab.startsWith("Bearer ")) {
            error(response, 401, "Unauthorized", "Debe iniciar sesión (falta el token Bearer)");
            return;
        }
        Optional<Sesion> sesion = jwt.validar(cab.substring(7));
        if (sesion.isEmpty()) {
            error(response, 401, "Unauthorized", "Token inválido o vencido");
            return;
        }
        Sesion s = sesion.get();
        if (!permitido(request.getMethod(), request.getRequestURI(), s.rol())) {
            error(response, 403, "Forbidden", "Su rol (" + s.rol() + ") no permite " + request.getMethod() + " en esta ruta");
            return;
        }
        request.setAttribute("sesion", s);
        chain.doFilter(new HttpServletRequestWrapper(request) {
            @Override public Principal getUserPrincipal() { return s::username; }
            @Override public boolean isUserInRole(String rol) { return s.rol().equals(rol); }
        }, res);
    }

    private boolean permitido(String metodo, String ruta, String rol) {
        if (ruta.startsWith("/api/v1/auth/")) return true;
        return switch (metodo) {
            case "GET" -> true;
            case "POST", "PUT" -> rol.equals("ADMIN") || rol.equals("MESERO");
            case "DELETE" -> rol.equals("ADMIN");
            default -> false;
        };
    }

    /** Rutas libres: login, carta y mesas del sitio público (solo activos) y la reserva pública. */
    private boolean esPublica(HttpServletRequest r) {
        String m = r.getMethod(), p = r.getRequestURI();
        if ("GET".equals(m)) {
            return (p.equals("/api/v1/platos") && r.getParameter("todos") == null)
                    || (p.equals("/api/v1/mesas") && r.getParameter("todas") == null);
        }
        return "POST".equals(m) && (p.equals("/api/v1/auth/login") || p.equals("/api/v1/reservas/publica"));
    }

    private void error(HttpServletResponse res, int codigo, String texto, String mensaje) throws IOException {
        res.setStatus(codigo);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        json.writeValue(res.getOutputStream(), ApiError.de(codigo, texto, mensaje));
    }
}
