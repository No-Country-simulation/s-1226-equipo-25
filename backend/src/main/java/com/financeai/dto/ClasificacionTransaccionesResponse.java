
package com.financeai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class ClasificacionTransaccionesResponse {
    
    @NotEmpty(message = "Lista de transacciones no puede estar vacia")
    private List<@Valid TransaccionClasificada> transacciones;
}
