
package com.financeai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.ArrayList;
import lombok.Data;

@Data
public class AnalisisFinancieroRequest {
    private Double ingresoMensual;
    @Min(0)
    @Max(100)
    private int nivelEndeudamiento;
    private enum frecuenciaAhorro{
        Alta,
        Media,
        Baja
    }
    private ArrayList<Transaccion> transacciones;
}
