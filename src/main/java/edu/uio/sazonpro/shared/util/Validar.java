package edu.uio.sazonpro.shared.util;

import java.math.BigDecimal;

/**
 * Reglas de validación reutilizadas por los servicios de todos los módulos.
 * Cada método lanza IllegalArgumentException (que el Servlet convierte en 400).
 */
public final class Validar {
    private static final String CORREO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    private static final String TELEFONO = "^0[0-9]{8,9}$";

    private Validar() {
    }

    public static String obligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    /** Texto opcional: devuelve "" si viene vacío. */
    public static String opcional(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static String longitud(String valor, int maximo, String campo) {
        if (valor != null && valor.length() > maximo) {
            throw new IllegalArgumentException(campo + " admite máximo " + maximo + " caracteres");
        }
        return valor;
    }

    public static String correo(String valor, boolean obligatorio) {
        String correo = obligatorio ? obligatorio(valor, "El correo es obligatorio") : opcional(valor);
        if (!correo.isEmpty() && !correo.matches(CORREO)) {
            throw new IllegalArgumentException("El formato del correo no es válido");
        }
        return correo.toLowerCase();
    }

    public static String telefono(String valor, boolean obligatorio) {
        String telefono = obligatorio ? obligatorio(valor, "El teléfono es obligatorio") : opcional(valor);
        if (!telefono.isEmpty() && !telefono.matches(TELEFONO)) {
            throw new IllegalArgumentException("El teléfono debe empezar con 0 y tener 9 o 10 dígitos");
        }
        return telefono;
    }

    public static int entero(Integer valor, int minimo, int maximo, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + " debe estar entre " + minimo + " y " + maximo);
        }
        return valor;
    }

    public static BigDecimal precio(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("El precio es obligatorio");
        }
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (valor.scale() > 2 || valor.precision() - Math.max(valor.scale(), 0) > 8) {
            throw new IllegalArgumentException("El precio admite máximo 8 enteros y 2 decimales");
        }
        return valor;
    }

    public static long id(Long valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("Seleccione " + campo);
        }
        return valor;
    }

    /** Cédula ecuatoriana opcional: "" se acepta; si viene, debe ser válida. */
    public static String cedula(String valor) {
        String cedula = opcional(valor);
        if (!cedula.isEmpty()) {
            String error = new edu.uio.sazonpro.cedula.service.CedulaService().validar(cedula);
            if (error != null) {
                throw new IllegalArgumentException(error);
            }
        }
        return cedula;
    }
}
