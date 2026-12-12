package edu.uio.sazonpro.cliente.service;

import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;

/**
 * Error de negocio: se pidió un cliente (por id) que no existe -> 404.
 */
public class ClienteNoEncontradoException extends RecursoNoEncontradoException {
    public ClienteNoEncontradoException(Long id) {
        super("No existe un cliente con id " + id);
    }
}
