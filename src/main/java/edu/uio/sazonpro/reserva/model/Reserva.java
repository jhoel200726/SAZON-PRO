package edu.uio.sazonpro.reserva.model;

import java.time.LocalDateTime;

/** Modelo: una reserva tal como se guarda en la tabla reservas. */
public record Reserva(
        Long id,
        LocalDateTime fechaHora,
        Integer personas,
        String notas,
        String estado,
        Long clienteId,
        String clienteNombre,
        Long mesaId,
        Integer mesaNumero,
        String codigo,
        String origen
) {
}
