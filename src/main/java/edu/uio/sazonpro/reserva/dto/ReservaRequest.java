package edu.uio.sazonpro.reserva.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** DTO: el JSON que llega en POST y PUT de /api/v1/reservas (y lo que arma el SOAP). */
public record ReservaRequest(
        @NotNull(message = "La fecha y hora son obligatorias") LocalDateTime fechaHora,
        @NotNull(message = "Las personas son obligatorias") @Min(value = 1, message = "Mínimo 1") @Max(value = 12, message = "Máximo 12") Integer personas,
        @Size(max = 500, message = "Máximo 500 caracteres") String notas,
        @Pattern(regexp = "^(PENDIENTE|CONFIRMADA|COMPLETADA|CANCELADA)?$", message = "Estado no válido") String estado,
        @NotNull(message = "Seleccione un cliente") Long clienteId,
        @NotNull(message = "Seleccione una mesa") Long mesaId
) {
}
