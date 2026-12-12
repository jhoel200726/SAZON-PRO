package edu.uio.sazonpro.plato.config;

import edu.uio.sazonpro.plato.controller.PlatoServlet;
import edu.uio.sazonpro.plato.service.PlatoService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registra el Servlet en el Tomcat que trae Spring Boot
 * (equivalente moderno de declararlo en web.xml).
 */
@Configuration
public class PlatoServletConfig {

    @Bean
    public ServletRegistrationBean<PlatoServlet> platoServlet(PlatoService platoService,
                                                                 JsonMapper jsonMapper) {
        PlatoServlet servlet = new PlatoServlet(platoService, jsonMapper);
        // "/api/v1/platos/*" atiende /api/platos Y /api/platos/5, /api/platos/6, ...
        ServletRegistrationBean<PlatoServlet> registro =
                new ServletRegistrationBean<>(servlet, "/api/v1/platos/*");
        registro.setName("platoServlet");
        return registro;
    }
}
