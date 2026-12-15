
package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import org.springframework.stereotype.Service;

@Service
public class AnalisisFinancieroService {
     private final InferenciaAiClient inferenciaAiClient;

    public AnalisisFinancieroService(InferenciaAiClient inferenciaAiClient) {
        this.inferenciaAiClient = inferenciaAiClient;
    }

    public AnalisisFinancieroResponse analizar(AnalisisFinancieroRequest request) {
        
        return inferenciaAiClient.predecir(request);
    }
}
