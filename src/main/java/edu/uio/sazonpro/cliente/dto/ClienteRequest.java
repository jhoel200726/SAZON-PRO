package edu.uio.sazonpro.cliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO: el JSON que llega en POST y PUT de /api/v1/clientes (Bean Validation). */
public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "Máximo 100 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") @Size(max = 120, message = "Máximo 120 caracteres") String correo,
        @NotBlank(message = "El teléfono es obligatorio") @Pattern(regexp = "^0[0-9]{8,9}$", message = "Debe empezar con 0 y tener 9 o 10 dígitos") String telefono,
        @Pattern(regexp = "^[0-9]{10}$", message = "La cédula debe tener 10 dígitos") String cedula
) {
}
