
package com.financeai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import lombok.Data;

@Data
public class ClasificacionTransaccionesRequest {
    
    @NotEmpty(message = "Lista de transacciones no puede estar vacia")
    private ArrayList<@Valid Transaccion> transacciones;
}
