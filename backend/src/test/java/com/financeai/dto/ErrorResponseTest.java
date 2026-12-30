
package com.financeai.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ErrorResponseTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaErrorResponceValido() {
        Map<String, String> details = new HashMap<>();
        details.put("valor", "El valor debe ser mayor a 0");

        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                "Datos inválidos",
                details
        );
        
        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertTrue(violations.isEmpty());

        assertEquals(400, error.getStatus());
        assertEquals("Bad Request", error.getError());
        assertEquals("Datos inválidos", error.getMessage());
        assertEquals(details, error.getDetails());
    }
    
    @Test
    void rechazaDetalleVacio(){
        Map<String, String> details = new HashMap<>();

        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                "Datos inválidos",
                details
        );

        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaMensajeVacio(){
        Map<String, String> details = new HashMap<>();
        details.put("valor", "El valor debe ser mayor a 0");

        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                "",
                details
        );

        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaErrorVacio(){
        Map<String, String> details = new HashMap<>();
        details.put("valor", "El valor debe ser mayor a 0");

        ErrorResponse error = new ErrorResponse(
                400,
                "",
                "Datos inválidos",
                details
        );

        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaStatusVacio(){
        Map<String, String> details = new HashMap<>();
        details.put("valor", "El valor debe ser mayor a 0");

        ErrorResponse error = new ErrorResponse(
                null,
                "Bad Request",
                "Datos inválidos",
                details
        );

        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaStatusMenor400(){
        Map<String, String> details = new HashMap<>();
        details.put("valor", "El valor debe ser mayor a 0");

        ErrorResponse error = new ErrorResponse(
                300,
                "Bad Request",
                "Datos inválidos",
                details
        );

        Set<ConstraintViolation<ErrorResponse>> violations =
            validator.validate(error);

        assertFalse(violations.isEmpty());
    }
}
