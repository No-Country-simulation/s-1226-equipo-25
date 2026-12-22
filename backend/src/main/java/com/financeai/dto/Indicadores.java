
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class Indicadores {
    
    @NotNull(message = "Ingreso mensual es obligatorio")
    @Positive(message = "Ingreso mensual debe ser mayor a 0")
    private Integer ingreso_mensual;
    
    @NotNull(message = "Total gastos es obligatorio")
    @DecimalMin(value = "0.0", message = "Nivel de endeudamiento minimo es 0")
    private Double total_gastos;
    
    @NotNull(message = "Nivel de endeudamiento es obligatorio")
    @DecimalMin(value = "0.0", message = "Nivel de endeudamiento minimo es 0")
    @DecimalMax(value = "100.0", message = "Nivel de endeudamiento maximo es 100")
    private Double nivel_endeudamiento;
    
    @NotNull(message = "Frecuancia de ahorro es obligatorio")
    @Pattern(
        regexp = "ALTA|MEDIA|BAJA",
        message = "La frecuencia debe ser ALTA, MEDIA o BAJA"
    )
    private String frecuencia_ahorro;
}
