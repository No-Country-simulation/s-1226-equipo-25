package com.financeai.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import lombok.Data;

@Data
public class ErrorResponse {

    
    @NotNull(message = "El status es obligatorio")
    @Min(value = 400, message = "El status debe ser como mínimo 400")
    private Integer status;

    @NotBlank(message = "El error es obligatorio")
    private String error;

    @NotBlank(message = "El mensaje es obligatorio")
    private String message;

    @NotEmpty(message = "Los detalles no pueden estar vacíos")
    private Map<String, String> details;

    public ErrorResponse(
            Integer status,
            String error,
            String message,
            Map<String, String> details) {

        this.status = status;
        this.error = error;
        this.message = message;
        this.details = details;
    }
}