
package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.config.EnvConfig;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.dto.Transaccion;
import com.financeai.dto.TransaccionClasificada;
import jakarta.validation.Validator;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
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
    
    // FUNCION UNICAMENTE MIENTRAS SE USA STUB
    private final Map<String, String> clasificaciones = Map.ofEntries(
        Map.entry("supermercado", "Alimentación"),
        Map.entry("disco", "Alimentación"),
        Map.entry("devoto", "Alimentación"),
        Map.entry("netflix", "Entretenimiento"),
        Map.entry("spotify", "Entretenimiento"),
        Map.entry("cine", "Entretenimiento"),
        Map.entry("farmacia", "Salud"),
        Map.entry("uber", "Transporte"),
        Map.entry("nafta", "Transporte"),
        Map.entry("ute", "Servicios"),
        Map.entry("antel", "Servicios")
    );
    
    // FUNCION UNICAMENTE MIENTRAS SE USA STUB
    private String obtenerCategoria(String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            return "Otros";
        }

        String texto = descripcion.toLowerCase().trim();

        for (Map.Entry<String, String> entry : clasificaciones.entrySet()) {

            if (texto.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "Otros";
    }

    public AnalisisFinancieroResponse predecir(AnalisisFinancieroRequest request) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            byte[] body = mapper.writeValueAsBytes(request);

            HttpURLConnection conn = (HttpURLConnection)
                URI.create(url + "/resumen-analisis-ia")
                .toURL()
                .openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setFixedLengthStreamingMode(body.length);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }
            
            int status = conn.getResponseCode();

            if (status >= 400) {
                throw new RuntimeException("Error HTTP: " + status);
            }

            try (InputStream is = conn.getResponseCode() < 400
                    ? conn.getInputStream()
                    : conn.getErrorStream()) {

                return mapper.readValue(is, AnalisisFinancieroResponse.class);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error al consultar el servicio de IA", e);
        }
    }
    
    public ClasificacionTransaccionesResponse clasificar(ClasificacionTransaccionesRequest request){
        // Se implementa un stub mientras esta en desarrollo el script de python
        List<TransaccionClasificada> clasificaciones = new ArrayList<>();
        
        for(Transaccion transaccion : request.getTransacciones()){
            TransaccionClasificada nuevaTransaccion = new TransaccionClasificada();
            String categoria = obtenerCategoria(transaccion.getDescripcion());
            
            nuevaTransaccion.setDescripcion(transaccion.getDescripcion());
            nuevaTransaccion.setValor(transaccion.getValor());
            nuevaTransaccion.setCategoria(categoria);
            
            clasificaciones.add(nuevaTransaccion);
        }
        
        ClasificacionTransaccionesResponse response =
        new ClasificacionTransaccionesResponse();

        response.setTransacciones(clasificaciones);

        return response;
    }
}
