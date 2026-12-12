package edu.uio.sazonpro.shared.exception;

/** El usuario está autenticado pero su rol no permite la operación -> 403. */
public class ProhibidoException extends RuntimeException {
    public ProhibidoException(String mensaje) { super(mensaje); }
}
