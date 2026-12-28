
package com.financeai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TransaccionClasificada {
    
    @NotEmpty(message = "Descripcion no puede estar vacia")
    private String descripcion;
    
    @NotEmpty(message = "Valor no puede estar vacio")
    @DecimalMin(value = "0.0", inclusive = false, message = "Valor debe ser mayor a 0")
    private Number valor;
    
    @NotEmpty(message = "Categoria no puede estar vacia")
    private String categoria;
    
    @NotNull(message = "Confianza es obligatorio")
    @DecimalMin(value = "0.0", message = "Probabilidad minimo es 0")
    @DecimalMax(value = "1.0", message = "Probabilidad maxima es 1")
    private Double confianza;
    
    @NotNull(message = "Perfil financiero es obligatorio")
    @Pattern(
        regexp = "BAJA|MEDIA|ALTA",
        message = "La frecuencia debe ser BAJA, MEDIA o ALTA"
    )
    private String nivel_confianza;
}
