
package com.financeai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.ArrayList;
import lombok.Data;

@Data
public class AnalisisFinancieroRequest {
    
    @NotNull(message = "Ingreso mensual es obligatorio")
    @PositiveOrZero(message = "Ingreso mensual debe ser mayor o igual a 0")
    private Double ingreso_mensual;
    
    @NotNull(message = "Nivel de endeudamiento es obligatorio")
    @DecimalMin(value = "0.0", message = "Nivel de endeudamiento minimo es 0")
    @DecimalMax(value = "100.0", message = "Nivel de endeudamiento maximo es 100")
    private int nivel_endeudamiento;
    
    @NotNull(message = "Frecuancia de ahorro es obligatorio")
    @Pattern(
        regexp = "ALTA|MEDIA|BAJA",
        message = "La frecuencia debe ser ALTA, MEDIA o BAJA"
    )
    private String frecuencia_ahorro;
    
    @NotEmpty(message = "Lista de transacciones no puede estar vacia")
    @Valid
    private ArrayList<Transaccion> transacciones;
}
