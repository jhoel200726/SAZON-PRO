package edu.uio.sazonpro.mesa.service;

import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;

/**
 * Error de negocio: se pidió una mesa (por id) que no existe -> 404.
 */
public class MesaNoEncontradaException extends RecursoNoEncontradoException {
    public MesaNoEncontradaException(Long id) {
        super("No existe una mesa con id " + id);
    }
}
