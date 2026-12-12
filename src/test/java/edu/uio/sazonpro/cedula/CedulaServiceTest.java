package edu.uio.sazonpro.cedula;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.uio.sazonpro.cedula.service.CedulaService;
import org.junit.jupiter.api.Test;

class CedulaServiceTest {
    private final CedulaService service = new CedulaService();

    @Test
    void cedulasValidas() {
        assertTrue(service.esValida("0931811087"));
        assertTrue(service.esValida("0910985993"));
    }

    @Test
    void cedulasInvalidas() {
        assertFalse(service.esValida("0931811088")); // verificador
        assertFalse(service.esValida("9931811087")); // provincia
        assertFalse(service.esValida("093181108"));  // longitud
        assertFalse(service.esValida("09A1811087")); // no numérica
        assertFalse(service.esValida(null));
    }
}
