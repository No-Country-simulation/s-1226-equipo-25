
package com.financeai.dto;

import java.util.ArrayList;
import lombok.Data;

@Data
public class ClasificacionTransaccionesRequest {
    
    private ArrayList<Transaccion> transacciones;
}
