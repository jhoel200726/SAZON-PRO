package edu.uio.sazonpro.shared.exception;

/** El cuerpo de la petición no viene en JSON -> HTTP 415. */
public class MedioNoSoportadoException extends RuntimeException {
    public MedioNoSoportadoException() {
        super("Envíe el cuerpo en JSON (Content-Type: application/json)");
    }
}
