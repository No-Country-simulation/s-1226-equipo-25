
package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.stereotype.Component;
import com.financeai.config.EnvConfig;


@Component
public class InferenciaAiClient {

    private final RestClient restClient;

    public InferenciaAiClient() {
    this.restClient = RestClient.builder()
            .baseUrl(EnvConfig.get("URL_MODEL", "localhost:3000"))
            .build();
}

    public AnalisisFinancieroResponse predecir(
            AnalisisFinancieroRequest request) {

        return restClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AnalisisFinancieroResponse.class);
    }
}
