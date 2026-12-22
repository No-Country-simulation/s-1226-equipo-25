
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransaccionClasificada {
    
    @NotEmpty(message = "Descripcion no puede estar vacia")
    private String descripcion;
    
    @NotNull(message = "Valor no puede estar vacio")
    @DecimalMin(value = "0.0", inclusive = false, message = "Valor debe ser mayor a 0")
    private Number valor;
    
    @NotEmpty(message = "Categoria no puede estar vacia")
    private String categoria;
}
