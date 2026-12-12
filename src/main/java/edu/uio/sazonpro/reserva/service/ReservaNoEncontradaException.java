package edu.uio.sazonpro.reserva.service;

import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;

/**
 * Error de negocio: se pidió una reserva (por id) que no existe -> 404.
 */
public class ReservaNoEncontradaException extends RecursoNoEncontradoException {
    public ReservaNoEncontradaException(Long id) {
        super("No existe una reserva con id " + id);
    }
}
