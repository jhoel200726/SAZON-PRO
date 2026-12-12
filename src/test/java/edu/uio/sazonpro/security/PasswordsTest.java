package edu.uio.sazonpro.security;

import edu.uio.sazonpro.shared.security.JwtService;
import edu.uio.sazonpro.shared.util.Passwords;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

/** Ejercicio S30: hash PBKDF2 con sal (sin base de datos). */
class PasswordsTest {

    @Test
    void verificaClaveCorrectaEIncorrecta() {
        String h = Passwords.hash("Clave#2026".toCharArray());
        assertTrue(Passwords.verify("Clave#2026".toCharArray(), h));
        assertFalse(Passwords.verify("clave#2026".toCharArray(), h));
    }

    @Test
    void mismaClaveGeneraHashesDistintosPorLaSal() {
        String a = Passwords.hash("igual".toCharArray());
        String b = Passwords.hash("igual".toCharArray());
        assertNotEquals(a, b);
        assertTrue(Passwords.verify("igual".toCharArray(), a));
        assertTrue(Passwords.verify("igual".toCharArray(), b));
    }

    @Test
    void jwtFirmaYRechazaManipulacion() {
        JwtService jwt = new JwtService("una-clave-de-prueba-de-32-caracteres-minimo", 1, JsonMapper.builder().build());
        String token = jwt.crear(new JwtService.Sesion("admin", "Administrador", "ADMIN"));
        assertEquals("ADMIN", jwt.validar(token).orElseThrow().rol());
        assertTrue(jwt.validar(token + "x").isEmpty());
        assertTrue(jwt.validar("basura").isEmpty());
    }
}
