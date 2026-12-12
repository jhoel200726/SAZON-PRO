package edu.uio.sazonpro.mesa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTO: el JSON que llega en POST y PUT de /api/v1/mesas. */
public record MesaRequest(
        @NotNull(message = "El número es obligatorio") @Min(value = 1, message = "Debe ser mayor a 0") Integer numero,
        @NotNull(message = "La capacidad es obligatoria") @Min(value = 1, message = "Mínimo 1") @Max(value = 20, message = "Máximo 20") Integer capacidad,
        @NotBlank(message = "La zona es obligatoria") @Size(max = 40, message = "Máximo 40 caracteres") String zona,
        Boolean activo
) {
}
