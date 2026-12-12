package edu.uio.sazonpro.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * CORS: el frontend corre en otro puerto (ej. http://localhost:5500), por eso el
 * navegador pide permiso antes de llamar a la API en http://localhost:8080.
 * Se aceptan orígenes de localhost / 127.0.0.1 (cualquier puerto) ; la autenticación va en la cabecera Authorization (JWT).
 */
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String origen = request.getHeader("Origin");
        if (origen != null && (origen.startsWith("http://localhost:") || origen.startsWith("http://127.0.0.1:"))) {
            response.setHeader("Access-Control-Allow-Origin", origen);
                        response.setHeader("Vary", "Origin");
            // Permite que el navegador lea las cabeceras propias y los tiempos detallados
            // (Resource Timing) que usa la página de comparación Servlet vs REST.
            response.setHeader("Access-Control-Expose-Headers", "X-Total-Clientes, X-Total-Reservas, X-Total-Mesas, X-Total-Platos, Location");
            response.setHeader("Timing-Allow-Origin", origen);
        }
        // Petición previa (preflight): se responde aquí mismo, sin llegar a los Servlets.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.setHeader("Access-Control-Max-Age", "3600");
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        chain.doFilter(req, res);
    }
}
