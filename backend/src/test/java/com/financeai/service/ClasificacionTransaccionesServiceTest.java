
package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ClasificacionTransaccionesServiceTest {
    private InferenciaAiClient inferenciaAiClient;
    private ClasificacionTransaccionesService service;

    @BeforeEach
    void setUp() {
        inferenciaAiClient = mock(InferenciaAiClient.class);
        service = new ClasificacionTransaccionesService(inferenciaAiClient);
    }
    
    @Test
    void clasificarLlamaAlClienteConElRequestRecibido() {
        ClasificacionTransaccionesRequest request = new ClasificacionTransaccionesRequest();

        when(inferenciaAiClient.clasificar(request))
                .thenReturn(new ClasificacionTransaccionesResponse());

        service.clasificar(request);

        verify(inferenciaAiClient).clasificar(request);
    }
    
    @Test
    void clasificarDevuelveLaRespuestaDelCliente() {
        ClasificacionTransaccionesRequest request = new ClasificacionTransaccionesRequest();
        ClasificacionTransaccionesResponse expected = new ClasificacionTransaccionesResponse();

        when(inferenciaAiClient.clasificar(request)).thenReturn(expected);

        ClasificacionTransaccionesResponse actual = service.clasificar(request);

        assertSame(expected, actual);
    }
}
