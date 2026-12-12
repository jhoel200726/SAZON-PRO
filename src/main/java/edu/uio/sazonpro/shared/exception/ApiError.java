package edu.uio.sazonpro.shared.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Cuerpo estándar de TODOS los errores de la API (REST y filtros). */
public record ApiError(int status, String error, String mensaje, Map<String, String> errores, LocalDateTime fecha) {
    public static ApiError de(int status, String error, String mensaje) {
        return new ApiError(status, error, mensaje, null, LocalDateTime.now());
    }
}
