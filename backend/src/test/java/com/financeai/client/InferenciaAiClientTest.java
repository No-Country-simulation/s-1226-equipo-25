package com.financeai.client;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.dto.Transaccion;
import com.github.tomakehurst.wiremock.WireMockServer;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import jakarta.validation.Validator;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;

public class InferenciaAiClientTest {

    private WireMockServer wireMockServer;
    private InferenciaAiClient client;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(options().dynamicPort());
        wireMockServer.start();

        client = new InferenciaAiClient(
                mock(Validator.class),
                "http://localhost:" + wireMockServer.port()
        );
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void predecirDevuelveRespuestaCorrectamente() {
        wireMockServer.stubFor(
                post(urlEqualTo("/resumen-analisis-ia"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("{}"))
        );

        ArrayList<Transaccion> transacciones = new ArrayList<>();
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);

        AnalisisFinancieroRequest request
                = new AnalisisFinancieroRequest();

        request.setFrecuencia_ahorro("MEDIA");
        request.setIngreso_mensual(140000);
        request.setNivel_endeudamiento(60.0);
        request.setTransacciones(transacciones);

        AnalisisFinancieroResponse response = client.predecir(request);

        assertNotNull(response);

        wireMockServer.verify(
                postRequestedFor(urlEqualTo("/resumen-analisis-ia"))
                        .withHeader("Content-Type", containing("application/json"))
        );
    }

    @Test
    void predecirEnviaUnaPeticionPost() {

        wireMockServer.stubFor(
                post(urlEqualTo("/resumen-analisis-ia"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("{}"))
        );

        client.predecir(new AnalisisFinancieroRequest());

        wireMockServer.verify(
                1,
                postRequestedFor(urlEqualTo("/resumen-analisis-ia"))
        );
    }

    @Test
    void predecirLanzaExcepcionCuandoServidorDevuelveError() {

        wireMockServer.stubFor(
                post(urlEqualTo("/resumen-analisis-ia"))
                        .willReturn(aResponse()
                                .withStatus(500)
                                .withBody("Internal Server Error"))
        );

        AnalisisFinancieroRequest request
                = new AnalisisFinancieroRequest();

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> client.predecir(request)
        );

        assertEquals(
                "Error en el servicio de inferencia IA. Código HTTP: 500",
                exception.getMessage()
        );
    }

    @Test
    void clasificarDevuelveRespuestaCorrectamente() {

        wireMockServer.stubFor(
                post(urlEqualTo("/clasificar-transacciones-ia"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                                {
                                    "transacciones_clasificadas": [
                                        {
                                            "descripcion": "Supermercado",
                                            "valor": 1500.0,
                                            "categoria": "Alimentacion"
                                        }
                                    ]
                                }
                                """))
        );

        ArrayList<Transaccion> transacciones = new ArrayList<>();

        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);

        ClasificacionTransaccionesRequest request
                = new ClasificacionTransaccionesRequest();

        request.setTransacciones(transacciones);

        ClasificacionTransaccionesResponse response
                = client.clasificar(request);

        assertNotNull(response);

        wireMockServer.verify(
                postRequestedFor(urlEqualTo("/clasificar-transacciones-ia"))
                        .withHeader("Content-Type", containing("application/json"))
        );
    }

    @Test
    void clasificarEnviaUnaPeticionPost() {

        wireMockServer.stubFor(
                post(urlEqualTo("/clasificar-transacciones-ia"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("{}"))
        );

        client.clasificar(new ClasificacionTransaccionesRequest());

        wireMockServer.verify(
                1,
                postRequestedFor(urlEqualTo("/clasificar-transacciones-ia"))
        );
    }

    @Test
    void clasificarLanzaExcepcionCuandoServidorDevuelveError() {

        wireMockServer.stubFor(
                post(urlEqualTo("/clasificar-transacciones-ia"))
                        .willReturn(aResponse()
                                .withStatus(500)
                                .withBody("Internal Server Error"))
        );

        ClasificacionTransaccionesRequest request
                = new ClasificacionTransaccionesRequest();

        assertThrows(
                RuntimeException.class,
                () -> client.clasificar(request)
        );
    }
}
