package edu.uio.sazonpro.shared.exception;

/**
 * Error de negocio: se pidió un registro (por id) que no existe -> HTTP 404.
 * Cada módulo tiene su propia subclase (ClienteNoEncontradoException, ...).
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
