package edu.uio.sazonpro.shared.util;

import edu.uio.sazonpro.shared.exception.ValidacionException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Bean Validation (@NotBlank, @Size, @Pattern...) para los DTO. Lo usan los Servlets REST y el servicio SOAP: mismas reglas. */
public final class ValidadorDto {
    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private ValidadorDto() { }

    public static void validar(Object dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }
        Set<ConstraintViolation<Object>> v = VALIDADOR.validate(dto);
        if (!v.isEmpty()) {
            Map<String, String> errores = new TreeMap<>();
            for (ConstraintViolation<Object> c : v) {
                errores.putIfAbsent(c.getPropertyPath().toString(), c.getMessage());
            }
            throw new ValidacionException(errores);
        }
    }
}
