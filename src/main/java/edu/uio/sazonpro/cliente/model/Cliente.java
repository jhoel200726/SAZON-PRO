package edu.uio.sazonpro.cliente.model;

/** Modelo: un cliente tal como se guarda en la tabla clientes. */
public record Cliente(
        Long id,
        String nombre,
        String correo,
        String telefono,
        String cedula
) {
}
