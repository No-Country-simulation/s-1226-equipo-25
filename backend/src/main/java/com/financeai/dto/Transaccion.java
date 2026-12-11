
package com.financeai.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class Transaccion {
    @Min(1)
    private String descripcion;
    private Double valor;
}
