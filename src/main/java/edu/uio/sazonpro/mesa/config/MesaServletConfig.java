package edu.uio.sazonpro.mesa.config;

import edu.uio.sazonpro.mesa.controller.MesaServlet;
import edu.uio.sazonpro.mesa.service.MesaService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registra el Servlet en el Tomcat que trae Spring Boot
 * (equivalente moderno de declararlo en web.xml).
 */
@Configuration
public class MesaServletConfig {

    @Bean
    public ServletRegistrationBean<MesaServlet> mesaServlet(MesaService mesaService,
                                                                 JsonMapper jsonMapper) {
        MesaServlet servlet = new MesaServlet(mesaService, jsonMapper);
        // "/api/v1/mesas/*" atiende /api/mesas Y /api/mesas/5, /api/mesas/6, ...
        ServletRegistrationBean<MesaServlet> registro =
                new ServletRegistrationBean<>(servlet, "/api/v1/mesas/*");
        registro.setName("mesaServlet");
        return registro;
    }
}
