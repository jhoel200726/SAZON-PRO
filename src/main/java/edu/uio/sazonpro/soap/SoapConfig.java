package edu.uio.sazonpro.soap;

import edu.uio.sazonpro.reserva.service.ReservaService;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapConfig {
    @Bean
    public ServletRegistrationBean<SoapReservaServlet> soapServlet(ReservaService servicio) {
        ServletRegistrationBean<SoapReservaServlet> r = new ServletRegistrationBean<>(new SoapReservaServlet(servicio), "/ws/reservas");
        r.setName("soapReservaServlet");
        return r;
    }
}
