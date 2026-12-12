package edu.uio.sazonpro.cedula.service;

import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Validación de cédulas ecuatorianas (algoritmo módulo 10).
 * Basado en https://gist.github.com/vickoman/7800717, corregido:
 *  - los coeficientes 2 se aplican a las posiciones IMPARES (1, 3, 5, 7, 9);
 *  - el dígito verificador es (10 - suma % 10) % 10 (el original fallaba, p. ej. con 0910985993);
 *  - la provincia puede ser 01-24 o 30 (ecuatorianos en el exterior);
 *  - el tercer dígito debe ser menor a 6 (persona natural).
 */
@Service
public class CedulaService {

    /** Devuelve un mensaje de error, o null si la cédula es válida. */
    public String validar(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return "La cédula debe tener exactamente 10 dígitos numéricos";
        }
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if ((provincia < 1 || provincia > 24) && provincia != 30) {
            return "Los dos primeros dígitos no corresponden a una provincia (01-24 o 30)";
        }
        if (cedula.charAt(2) - '0' >= 6) {
            return "El tercer dígito debe ser menor a 6";
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = cedula.charAt(i) - '0';
            if (i % 2 == 0) { // posiciones 1, 3, 5, 7, 9
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
        }
        int verificador = (10 - suma % 10) % 10;
        if (verificador != cedula.charAt(9) - '0') {
            return "El dígito verificador no coincide: la cédula es incorrecta";
        }
        return null;
    }

    public boolean esValida(String cedula) {
        return validar(cedula) == null;
    }

    /** Respuesta lista para JSON. */
    public Map<String, Object> consultar(String cedula) {
        String error = validar(cedula);
        return Map.of(
                "cedula", cedula == null ? "" : cedula,
                "valida", error == null,
                "mensaje", error == null ? "La cédula es correcta" : error);
    }
}
