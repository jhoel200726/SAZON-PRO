package edu.uio.sazonpro.plato.model;

import java.math.BigDecimal;

/** Modelo: un plato tal como se guarda en la tabla platos. */
public record Plato(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String categoria,
        Boolean destacado,
        Boolean activo
) {
}
