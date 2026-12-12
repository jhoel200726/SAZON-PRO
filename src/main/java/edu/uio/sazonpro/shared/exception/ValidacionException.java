package edu.uio.sazonpro.shared.exception;

import java.util.Map;

/** Bean Validation falló: errores por campo -> 400. Extiende IllegalArgumentException para que SOAP la convierta en Fault. */
public class ValidacionException extends IllegalArgumentException {
    private final Map<String, String> errores;

    public ValidacionException(Map<String, String> errores) {
        super("Datos inválidos: " + errores);
        this.errores = errores;
    }

    public Map<String, String> getErrores() { return errores; }
}
