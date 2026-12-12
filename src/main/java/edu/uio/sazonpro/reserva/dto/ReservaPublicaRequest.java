package edu.uio.sazonpro.reserva.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** DTO: el JSON del sitio público (POST /api/v1/reservas/publica). */
public record ReservaPublicaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "Máximo 100 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String correo,
        @NotBlank(message = "El teléfono es obligatorio") @Pattern(regexp = "^0[0-9]{8,9}$", message = "Debe empezar con 0 y tener 9 o 10 dígitos") String telefono,
        @NotNull(message = "Seleccione una mesa") Long mesaId,
        @NotNull(message = "Las personas son obligatorias") @Min(value = 1, message = "Mínimo 1") @Max(value = 12, message = "Máximo 12") Integer personas,
        @NotNull(message = "La fecha y hora son obligatorias") LocalDateTime fechaHora,
        @Size(max = 500, message = "Máximo 500 caracteres") String notas
) {
}
