package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.config.EnvConfig;
import com.financeai.dto.Indicadores;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.stereotype.Component;

@Component
public class InferenciaAiClient {

    private final RestClient restClient;
    private final Validator validator;

    public InferenciaAiClient(Validator validator) {
        this.validator = validator;

        this.restClient = RestClient.builder()
                .baseUrl(EnvConfig.get("URL_MODEL", "http://localhost:3000"))
                .build();
    }

    public AnalisisFinancieroResponse predecir(
            AnalisisFinancieroRequest request, Indicadores indicadores) {
        
        Map<String, Object> datos = new HashMap<>();

        datos.put("ingreso_mensual", indicadores.getIngresoMensual());
        datos.put("nivel_endeudamiento", indicadores.getNivelEndeudamiento());
        datos.put("frecuencia_ahorro", indicadores.getFrecuenciaAhorro());
        datos.put("transacciones", request.getTransacciones());
        datos.put("total_gastos", indicadores.getTotalGastos());

        AnalisisFinancieroResponse response = restClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve()
                .body(AnalisisFinancieroResponse.class);

        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
                validator.validate(response);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return response;
    }
}