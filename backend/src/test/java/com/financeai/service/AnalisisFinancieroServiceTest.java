package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.ProgresoAnalisisResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ScheduledFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnalisisFinancieroServiceTest {

    private final InferenciaAiClient cliente = mock(InferenciaAiClient.class);
    private final AnalisisFinancieroRequest request = mock(AnalisisFinancieroRequest.class);
    private final AnalisisFinancieroResponse respuesta = mock(AnalisisFinancieroResponse.class);
    private final TaskScheduler scheduler = mock(TaskScheduler.class);
    private final Queue<Runnable> inferencias = new ArrayDeque<>();
    private final Queue<Runnable> etapas = new ArrayDeque<>();
    private final EmisorPrueba emisor = new EmisorPrueba();
    private final AnalisisFinancieroService servicio
            = new AnalisisFinancieroService(cliente, inferencias::add, scheduler);

    @BeforeEach
    void setUp() {
        when(cliente.predecir(request)).thenReturn(respuesta);
        doAnswer(invocacion -> {
            etapas.add(invocacion.getArgument(0, Runnable.class));
            return mock(ScheduledFuture.class);
        }).when(scheduler).schedule(any(Runnable.class), any(Instant.class));
    }

    @Test
    void analizarDevuelveLaRespuestaDelCliente() {
        assertSame(respuesta, servicio.analizar(request));
        verify(cliente).predecir(request);
        verifyNoInteractions(scheduler);
    }

    @Test
    void analizarPropagaElErrorDelCliente() {
        RuntimeException error = new RuntimeException("Modelo no disponible");
        when(cliente.predecir(request)).thenThrow(error);
        assertSame(error, assertThrows(RuntimeException.class, () -> servicio.analizar(request)));
    }

    @Test
    void siLaInferenciaTerminaPrimeroEsperaLasTresEtapas() {
        servicio.analizarConProgreso(request, emisor);
        assertEquals(List.of("CLASIFICACION EN_PROGRESO"), emisor.eventos);
        inferencias.remove().run();
        etapas.remove().run();
        etapas.remove().run();
        assertEquals(0, emisor.cierres);
        assertNull(emisor.resultado);
        etapas.remove().run();

        assertEquals(List.of(
                "CLASIFICACION EN_PROGRESO", "CLASIFICACION COMPLETADO",
                "INDICADORES EN_PROGRESO", "INDICADORES COMPLETADO",
                "RECOMENDACIONES EN_PROGRESO", "RECOMENDACIONES COMPLETADO",
                "resultado"), emisor.eventos);
        assertSame(respuesta, emisor.resultado);
        assertEquals(1, emisor.cierres);
        verify(cliente).predecir(request);
    }

    @Test
    void siElProgresoTerminaPrimeroEsperaLaInferencia() {
        servicio.analizarConProgreso(request, emisor);
        for (int i = 0; i < 3; i++) {
            etapas.remove().run();
        }
        assertEquals(5, emisor.eventos.size());
        assertNull(emisor.resultado);
        assertEquals(0, emisor.cierres);
        inferencias.remove().run();
        assertSame(respuesta, emisor.resultado);
        assertEquals(1, emisor.cierres);
    }

    @Test
    void errorDeInferenciaSeInformaEnLaEtapaActualUnaSolaVez() {
        when(cliente.predecir(request)).thenThrow(new RuntimeException("Error de IA"));
        servicio.analizarConProgreso(request, emisor);
        etapas.remove().run();
        inferencias.remove().run();
        etapas.remove().run();
        assertEquals(List.of("CLASIFICACION EN_PROGRESO", "CLASIFICACION COMPLETADO",
                "INDICADORES EN_PROGRESO", "INDICADORES ERROR"), emisor.eventos);
        assertNull(emisor.resultado);
        assertEquals(1, emisor.cierres);
    }

    @Test
    void timeoutDescartaLaRespuestaTardia() {
        servicio.analizarConProgreso(request, emisor);
        emisor.timeout.run();
        inferencias.remove().run();
        etapas.remove().run();
        assertEquals(List.of("CLASIFICACION EN_PROGRESO", "CLASIFICACION ERROR"),
                emisor.eventos);
        assertNull(emisor.resultado);
        assertEquals(1, emisor.cierres);
    }

    @Test
    void desconexionDetieneLosEnvios() {
        servicio.analizarConProgreso(request, emisor);
        emisor.fin.run();
        etapas.remove().run();
        inferencias.remove().run();
        assertEquals(List.of("CLASIFICACION EN_PROGRESO"), emisor.eventos);
        assertNull(emisor.resultado);
        assertTrue(etapas.isEmpty());
    }

    @Test
    void siFallaElPrimerEnvioNoIniciaLaInferencia() {
        emisor.desconectado = true;
        servicio.analizarConProgreso(request, emisor);
        assertTrue(inferencias.isEmpty());
        assertTrue(emisor.eventos.isEmpty());
        verifyNoInteractions(cliente, scheduler);
    }

    private static class EmisorPrueba extends SseEmitter {

        final List<String> eventos = new ArrayList<>();
        AnalisisFinancieroResponse resultado;
        Runnable timeout;
        Runnable fin;
        int cierres;
        boolean desconectado;

        @Override
        public void onTimeout(Runnable callback) {
            timeout = callback;
        }

        @Override
        public void onCompletion(Runnable callback) {
            fin = callback;
        }

        @Override
        public void complete() {
            cierres++;
        }

        @Override
        public void send(SseEventBuilder evento) throws IOException {
            if (desconectado) {
                throw new IOException("Conexión cerrada");
            }
            for (var parte : evento.build()) {
                Object dato = parte.getData();
                if (dato instanceof ProgresoAnalisisResponse) {
                    ProgresoAnalisisResponse p = (ProgresoAnalisisResponse) dato;
                    eventos.add(p.getEtapa() + " " + p.getEstado());
                } else if (dato instanceof AnalisisFinancieroResponse) {
                    resultado = (AnalisisFinancieroResponse) dato;
                    eventos.add("resultado");
                }
            }
        }
    }
}
