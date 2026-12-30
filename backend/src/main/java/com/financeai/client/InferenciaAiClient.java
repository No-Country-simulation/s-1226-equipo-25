package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.config.EnvConfig;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import jakarta.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class InferenciaAiClient {

    private final String url;
    private final RestClient restClient;
    private final Validator validator;

    @Autowired
    public InferenciaAiClient(Validator validator) {
        this(validator, EnvConfig.get("URL_MODEL", "http://localhost:8000"));
    }

    InferenciaAiClient(Validator validator, String url) {
        this.validator = validator;
        this.url = url;

        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    public AnalisisFinancieroResponse predecir(AnalisisFinancieroRequest request) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            byte[] body = mapper.writeValueAsBytes(request);

            HttpURLConnection conn = (HttpURLConnection) URI.create(url + "/resumen-analisis-ia")
                    .toURL()
                    .openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setFixedLengthStreamingMode(body.length);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }

            int statusCode = conn.getResponseCode();

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException(
                        "Error en el servicio de inferencia IA. Código HTTP: " + statusCode
                );
            }

            try (InputStream is = conn.getInputStream()) {
                return mapper.readValue(is, AnalisisFinancieroResponse.class);
            }

        } catch (IOException | JacksonException e) {
            throw new RuntimeException("Error al consultar el servicio de IA", e);
        }
    }

    public ClasificacionTransaccionesResponse clasificar(
            ClasificacionTransaccionesRequest request) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            byte[] body = mapper.writeValueAsBytes(request);

            HttpURLConnection conn = (HttpURLConnection) URI.create(url + "/clasificar-transacciones-ia")
                    .toURL()
                    .openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setFixedLengthStreamingMode(body.length);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }

            int statusCode = conn.getResponseCode();

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException(
                        "Error en el servicio de inferencia IA. Código HTTP: "
                        + statusCode
                );
            }

            try (InputStream is = conn.getInputStream()) {
                return mapper.readValue(
                        is,
                        ClasificacionTransaccionesResponse.class
                );
            }

        } catch (IOException | JacksonException e) {
            throw new RuntimeException(
                    "Error al consultar el servicio de IA", e
            );
        }
    }
}
