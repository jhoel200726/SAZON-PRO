package edu.uio.sazonpro.config;

import edu.uio.sazonpro.shared.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/** Registra los filtros en Tomcat (equivale a web.xml). Orden: primero CORS (también para 401/403) y luego JWT. */
@Configuration
public class FiltrosConfig {

    @Bean
    public JwtService jwtService(@Value("${app.jwt.secret}") String secreto,
                                 @Value("${app.jwt.horas:8}") long horas, JsonMapper json) {
        return new JwtService(secreto, horas, json);
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        FilterRegistrationBean<CorsFilter> registro = new FilterRegistrationBean<>(new CorsFilter());
        registro.addUrlPatterns("/api/*");
        registro.setName("corsFilter");
        registro.setOrder(1);
        return registro;
    }

    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilter(JwtService jwt, JsonMapper json) {
        FilterRegistrationBean<JwtFilter> registro = new FilterRegistrationBean<>(new JwtFilter(jwt, json));
        registro.addUrlPatterns("/api/*");
        registro.setName("jwtFilter");
        registro.setOrder(2);
        return registro;
    }
}
