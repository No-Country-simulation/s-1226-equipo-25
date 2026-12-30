package com.financeai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class AnalisisFinancieroResponse {
    
    @NotNull(message = "Perfil financiero es obligatorio")
    @Pattern(
        regexp = "Saludable|En observación|En riesgo",
        message = "El perfil debe ser Saludable, En observación o En riesgo"
    )
    private String perfil_financiero;

    // Obsoleto en v1.1: el motor determinístico no produce una probabilidad del perfil.
    @DecimalMin(value = "0.0", message = "Probabilidad minimo es 0")
    @DecimalMax(value = "1.0", message = "Probabilidad maxima es 1")
    private Double probabilidad;

    @NotBlank(message = "Motivo es obligatorio")
    private String motivo;
    
    @NotEmpty(message = "Resumen gastos es obligatorio")
    private Map<String,Double> resumen_gastos;
    
    @NotNull(message = "Indicadores no puede estar vacia")
    @Valid
    private Indicadores indicadores;
    
    @NotEmpty(message = "Recomendaciones no puede estar vacia")
    private List<String> recomendaciones;
    
}
