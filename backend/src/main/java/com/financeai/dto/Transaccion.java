
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Transaccion {
    
    @NotBlank(message = "Descripcion no puede estar vacia")
    private String descripcion;
    
    @NotNull(message = "Valor no puede estar vacio")
    @DecimalMin(value = "0.0", inclusive = false, message = "Valor debe ser mayor a 0")
    private Double valor;
}
