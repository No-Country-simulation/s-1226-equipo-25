
package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AnalisisFinancieroServiceTest {
    private InferenciaAiClient inferenciaAiClient;
    private AnalisisFinancieroService service;

    @BeforeEach
    void setUp() {
        inferenciaAiClient = mock(InferenciaAiClient.class);
        service = new AnalisisFinancieroService(inferenciaAiClient);
    }
    
    @Test
    void analizarLlamaAlClienteConElRequestRecibido() {
        AnalisisFinancieroRequest request = new AnalisisFinancieroRequest();

        when(inferenciaAiClient.predecir(request))
                .thenReturn(new AnalisisFinancieroResponse());

        service.analizar(request);

        verify(inferenciaAiClient).predecir(request);
    }
    
    @Test
    void analizarDevuelveLaRespuestaDelCliente() {
        AnalisisFinancieroRequest request = new AnalisisFinancieroRequest();
        AnalisisFinancieroResponse expected = new AnalisisFinancieroResponse();

        when(inferenciaAiClient.predecir(request)).thenReturn(expected);

        AnalisisFinancieroResponse actual = service.analizar(request);

        assertSame(expected, actual);
    }
}
