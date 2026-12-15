
package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.Indicadores;
import com.financeai.dto.Transaccion;
import org.springframework.stereotype.Service;

@Service
public class AnalisisFinancieroService {
     private final InferenciaAiClient inferenciaAiClient;

    public AnalisisFinancieroService(InferenciaAiClient inferenciaAiClient) {
        this.inferenciaAiClient = inferenciaAiClient;
    }

    public AnalisisFinancieroResponse analizar(AnalisisFinancieroRequest request) {
        
        Indicadores indicadores = calcularIndicadores(request);
        
        return inferenciaAiClient.predecir(request, indicadores);
    }
    
     private Indicadores calcularIndicadores(AnalisisFinancieroRequest request) {

        Indicadores indicadores = new Indicadores();
        
        double ingreso = request.getIngreso_mensual();
        double gastos = 0;
        
        for(Transaccion transaccion : request.getTransacciones()){
            gastos += transaccion.getValor();
        }
        
        indicadores.setIngresoMensual(ingreso);
        indicadores.setTotalGastos(gastos);
        indicadores.setNivelEndeudamiento(request.getNivel_endeudamiento());
        indicadores.setFrecuenciaAhorro(request.getFrecuencia_ahorro());
        
        return indicadores;
     }
}
