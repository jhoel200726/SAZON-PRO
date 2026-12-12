package edu.uio.sazonpro.usuario.config;

import edu.uio.sazonpro.shared.security.JwtService;
import edu.uio.sazonpro.usuario.controller.AuthServlet;
import edu.uio.sazonpro.usuario.repository.UsuarioRepository;
import edu.uio.sazonpro.usuario.service.AuthService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/** Composition root del módulo usuario: repositorio -> servicio -> Servlet. */
@Configuration
public class UsuarioServletConfig {

    @Bean
    public AuthService authService(UsuarioRepository usuarioRepository, JwtService jwtService) {
        return new AuthService(usuarioRepository, jwtService);
    }

    @Bean
    public ServletRegistrationBean<AuthServlet> authServlet(AuthService authService, JsonMapper jsonMapper) {
        ServletRegistrationBean<AuthServlet> registro = new ServletRegistrationBean<>(new AuthServlet(authService, jsonMapper), "/api/v1/auth/*");
        registro.setName("authServlet");
        return registro;
    }
}
