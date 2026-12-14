
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.ArrayList;
import lombok.Data;

@Data
public class AnalisisFinancieroRequest {
    
    @NotNull(message = "Ingreso mensual es obligatorio")
    @PositiveOrZero(message = "Ingreso mensual debe ser mayor o igual a 0")
    private Double ingresoMensual;
    
    @NotNull(message = "Nivel de endeudamiento es obligatorio")
    @DecimalMin(value = "0.0", message = "Nivel de endeudamiento minimo es 0")
    @DecimalMax(value = "100.0", message = "Nivel de endeudamiento minimo es 100")
    private int nivelEndeudamiento;
    
    @NotNull(message = "Frecuancia de ahorro es obligatorio")
    private frecuenciaAhorro frecuenciaAhorro;
    
    @NotEmpty(message = "Lista de transacciones no puede estar vacia")
    private ArrayList<Transaccion> transacciones;
    
    private enum frecuenciaAhorro{
        Alta,
        Media,
        Baja
    }
}
