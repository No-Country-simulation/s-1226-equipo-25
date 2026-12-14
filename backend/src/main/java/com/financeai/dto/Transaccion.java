
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class Transaccion {
    
    @NotEmpty
    private String descripcion;
    
    @DecimalMin(value = "0.0", inclusive = false)
    private Double valor;
}
