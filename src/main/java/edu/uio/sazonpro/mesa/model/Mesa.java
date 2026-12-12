package edu.uio.sazonpro.mesa.model;

/** Modelo: una mesa tal como se guarda en la tabla mesas. */
public record Mesa(
        Long id,
        Integer numero,
        Integer capacidad,
        String zona,
        Boolean activo
) {
}
