package edu.uio.sazonpro.shared.exception;

/**
 * Error de negocio: la operación choca con datos que ya existen
 * (duplicados, horarios ocupados, registros relacionados) -> HTTP 409.
 */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
