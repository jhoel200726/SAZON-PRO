package edu.uio.sazonpro.reserva.config;

import edu.uio.sazonpro.reserva.controller.ReservaServlet;
import edu.uio.sazonpro.reserva.service.ReservaService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registra el Servlet en el Tomcat que trae Spring Boot
 * (equivalente moderno de declararlo en web.xml).
 */
@Configuration
public class ReservaServletConfig {

    @Bean
    public ServletRegistrationBean<ReservaServlet> reservaServlet(ReservaService reservaService,
                                                                 JsonMapper jsonMapper) {
        ReservaServlet servlet = new ReservaServlet(reservaService, jsonMapper);
        // "/api/v1/reservas/*" atiende /api/reservas Y /api/reservas/5, /api/reservas/6, ...
        ServletRegistrationBean<ReservaServlet> registro =
                new ServletRegistrationBean<>(servlet, "/api/v1/reservas/*");
        registro.setName("reservaServlet");
        return registro;
    }
}
