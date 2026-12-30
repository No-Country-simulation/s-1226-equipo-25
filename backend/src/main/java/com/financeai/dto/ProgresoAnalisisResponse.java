
package com.financeai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ProgresoAnalisisResponse {
    @NotNull(message = "Etapa es obligatorio")
    @Pattern(
        regexp = "CLASIFICACION|INDICADORES|RECOMENDACIONES|ANALISIS",
        message = "La etapa debe ser CLASIFICACION, INDICADORES, RECOMENDACIONES o ANALISIS"
    )
    private String etapa;
    
    @NotNull(message = "Estado es obligatorio")
    @Pattern(
        regexp = "PENDIENTE|EN_PROGRESO|COMPLETADO|ERROR",
        message = "El Estado debe ser PENDIENTE, EN_PROGRESO, COMPLETADO o ERROR"
    )
    private String estado;
    
    @NotBlank(message = "Mensaje es obligatorio")
    private String mensaje;
}
