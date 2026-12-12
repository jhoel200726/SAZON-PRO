package edu.uio.sazonpro.cedula.config;

import edu.uio.sazonpro.cedula.controller.CedulaServlet;
import edu.uio.sazonpro.cedula.service.CedulaService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class CedulaServletConfig {

    @Bean
    public ServletRegistrationBean<CedulaServlet> cedulaServlet(CedulaService cedulaService,
                                                               JsonMapper jsonMapper) {
        ServletRegistrationBean<CedulaServlet> registro =
                new ServletRegistrationBean<>(new CedulaServlet(cedulaService, jsonMapper), "/api/v1/cedulas/*");
        registro.setName("cedulaServlet");
        return registro;
    }
}
