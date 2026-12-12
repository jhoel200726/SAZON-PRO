package edu.uio.sazonpro.cliente.config;

import edu.uio.sazonpro.cliente.controller.ClienteServlet;
import edu.uio.sazonpro.cliente.service.ClienteService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registra el Servlet en el Tomcat que trae Spring Boot
 * (equivalente moderno de declararlo en web.xml).
 */
@Configuration
public class ClienteServletConfig {

    @Bean
    public ServletRegistrationBean<ClienteServlet> clienteServlet(ClienteService clienteService,
                                                                 JsonMapper jsonMapper) {
        ClienteServlet servlet = new ClienteServlet(clienteService, jsonMapper);
        // "/api/v1/clientes/*" atiende /api/clientes Y /api/clientes/5, /api/clientes/6, ...
        ServletRegistrationBean<ClienteServlet> registro =
                new ServletRegistrationBean<>(servlet, "/api/v1/clientes/*");
        registro.setName("clienteServlet");
        return registro;
    }
}
