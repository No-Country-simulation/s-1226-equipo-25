package com.financeai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
        regexp = "SALUDABLE|EN OBSERVACION|EN RIESGO",
        message = "La frecuencia debe ser SALUDABLE, EN OBSERVACION o EN RIESGO"
    )
    private String perfil_financiero;
    
    @NotNull(message = "Probabilidad es obligatorio")
    @DecimalMin(value = "0.0", message = "Probabilidad minimo es 0")
    @DecimalMax(value = "1.0", message = "Probabilidad maxima es 1")
    private Double probabilidad;
    
    @NotEmpty(message = "Resumen gastos es obligatorio")
    private Map<String,Double> resumen_gastos;
    
    @NotNull(message = "Indicadores no puede estar vacia")
    @Valid
    private Indicadores indicadores;
    
    @NotEmpty(message = "Recomendaciones no puede estar vacia")
    private List<String> recomendaciones;
    
}
