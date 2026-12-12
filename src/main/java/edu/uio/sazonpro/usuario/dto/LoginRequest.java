package edu.uio.sazonpro.usuario.dto;

import jakarta.validation.constraints.NotBlank;

/** DTO del login: {"username":"admin","password":"..."}. */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio") String username,
        @NotBlank(message = "La clave es obligatoria") String password) { }
