package edu.uio.sazonpro.cedula.controller;

import edu.uio.sazonpro.cedula.service.CedulaService;
import edu.uio.sazonpro.shared.servlet.JsonServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/** GET /api/cedulas/{numero} -> {cedula, valida, mensaje} (200). Conserva ceros iniciales. */
public class CedulaServlet extends JsonServlet {
    private final CedulaService cedulaService;

    public CedulaServlet(CedulaService cedulaService, JsonMapper jsonMapper) {
        super(jsonMapper);
        this.cedulaService = cedulaService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String path = request.getPathInfo(); // "/0931811087"
            if (path == null || path.length() < 2) {
                throw new IllegalArgumentException("Indique la cédula en la URL: /api/cedulas/{numero}");
            }
            escribirJson(response, HttpServletResponse.SC_OK, cedulaService.consultar(path.substring(1)));
        } catch (RuntimeException e) {
            responderError(response, e);
        }
    }
}
