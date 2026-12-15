package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.config.EnvConfig;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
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
            AnalisisFinancieroRequest request) {

        AnalisisFinancieroResponse response = restClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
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