package edu.uio.sazonpro.plato.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** DTO: el JSON que llega en POST y PUT de /api/v1/platos. */
public record PlatoRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "Máximo 100 caracteres") String nombre,
        @Size(max = 400, message = "Máximo 400 caracteres") String descripcion,
        @NotNull(message = "El precio es obligatorio") @Positive(message = "Debe ser mayor a 0") @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales") BigDecimal precio,
        @NotBlank(message = "La categoría es obligatoria") @Size(max = 40, message = "Máximo 40 caracteres") String categoria,
        Boolean destacado,
        Boolean activo
) {
}
