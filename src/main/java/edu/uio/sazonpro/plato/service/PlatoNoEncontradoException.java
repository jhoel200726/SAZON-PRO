package edu.uio.sazonpro.plato.service;

import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;

/**
 * Error de negocio: se pidió un plato (por id) que no existe -> 404.
 */
public class PlatoNoEncontradoException extends RecursoNoEncontradoException {
    public PlatoNoEncontradoException(Long id) {
        super("No existe un plato con id " + id);
    }
}
