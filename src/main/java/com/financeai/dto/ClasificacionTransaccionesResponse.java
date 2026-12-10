
package com.financeai.dto;

import java.util.ArrayList;
import lombok.Data;

@Data
public class ClasificacionTransaccionesResponse {
    
    private ArrayList<TransaccionClasificada> transaccionesClasificadas;
}
