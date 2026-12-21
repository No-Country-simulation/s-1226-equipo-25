
package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import org.springframework.stereotype.Service;

@Service
public class ClasificacionTransaccionesService {

    private final InferenciaAiClient inferenciaAiClient;

    public ClasificacionTransaccionesService(InferenciaAiClient inferenciaAiClient) {
        this.inferenciaAiClient = inferenciaAiClient;
    }

    public ClasificacionTransaccionesResponse clasificar(ClasificacionTransaccionesRequest request) {
        return inferenciaAiClient.clasificar(request);
    }
    
}
