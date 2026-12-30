package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.dto.ProgresoAnalisisResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClasificacionTransaccionesServiceTest {

    private final InferenciaAiClient cliente
            = mock(InferenciaAiClient.class);

    private final ClasificacionTransaccionesRequest request
            = mock(ClasificacionTransaccionesRequest.class);

    private final ClasificacionTransaccionesResponse respuesta
            = mock(ClasificacionTransaccionesResponse.class);

    private final TaskScheduler scheduler
            = mock(TaskScheduler.class);

    private final ScheduledFuture<?> tarea
            = mock(ScheduledFuture.class);

    private final Queue<Runnable> inferencias
            = new ArrayDeque<>();

    private final Queue<Runnable> etapas
            = new ArrayDeque<>();

    private final EmisorPrueba emisor
            = new EmisorPrueba();

    private final ClasificacionTransaccionesService servicio
            = new ClasificacionTransaccionesService(
                    cliente,
                    inferencias::add,
                    scheduler
            );

    @BeforeEach
    void setUp() {

        when(cliente.clasificar(request))
                .thenReturn(respuesta);

        doAnswer(invocacion -> {
            etapas.add(
                    invocacion.getArgument(0, Runnable.class)
            );

            return tarea;

        }).when(scheduler).schedule(
                any(Runnable.class),
                any(Instant.class)
        );
    }

    @Test
    void clasificarDevuelveLaRespuestaDelCliente() {

        ClasificacionTransaccionesResponse resultado
                = servicio.clasificar(request);

        assertSame(respuesta, resultado);

        verify(cliente).clasificar(request);
        verifyNoInteractions(scheduler);
    }

    @Test
    void clasificarPropagaElErrorDelCliente() {

        RuntimeException error
                = new RuntimeException("Modelo no disponible");

        when(cliente.clasificar(request))
                .thenThrow(error);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicio.clasificar(request)
        );

        assertSame(error, excepcion);

        verify(cliente).clasificar(request);
    }

    @Test
    void clasificarConProgresoEnviaEstadoInicial() {

        servicio.clasificarConProgreso(request, emisor);

        assertEquals(
                List.of("CLASIFICACION EN_PROGRESO"),
                emisor.eventos
        );

        assertEquals(
                "Clasificando gastos",
                emisor.mensajes.get(0)
        );

        assertNull(emisor.resultado);
        assertEquals(0, emisor.cierres);
    }

    @Test
    void siLaInferenciaTerminaPrimeroEsperaElProgreso() {

        servicio.clasificarConProgreso(request, emisor);

        inferencias.remove().run();

        assertNull(emisor.resultado);
        assertEquals(0, emisor.cierres);

        etapas.remove().run();

        assertEquals(
                List.of(
                        "CLASIFICACION EN_PROGRESO",
                        "CLASIFICACION COMPLETADO",
                        "resultado"
                ),
                emisor.eventos
        );

        assertEquals(
                "Gastos clasificados correctamente",
                emisor.mensajes.get(1)
        );

        assertSame(respuesta, emisor.resultado);
        assertEquals(1, emisor.cierres);

        verify(cliente).clasificar(request);
        verify(tarea).cancel(false);
    }

    @Test
    void siElProgresoTerminaPrimeroEsperaLaInferencia() {

        servicio.clasificarConProgreso(request, emisor);

        etapas.remove().run();

        assertEquals(
                List.of("CLASIFICACION EN_PROGRESO"),
                emisor.eventos
        );

        assertNull(emisor.resultado);
        assertEquals(0, emisor.cierres);

        inferencias.remove().run();

        assertEquals(
                List.of(
                        "CLASIFICACION EN_PROGRESO",
                        "CLASIFICACION COMPLETADO",
                        "resultado"
                ),
                emisor.eventos
        );

        assertSame(respuesta, emisor.resultado);
        assertEquals(1, emisor.cierres);

        verify(cliente).clasificar(request);
    }

    @Test
    void errorDeInferenciaEnviaEstadoError() {

        when(cliente.clasificar(request))
                .thenThrow(
                        new RuntimeException("Error de inferencia")
                );

        servicio.clasificarConProgreso(request, emisor);

        inferencias.remove().run();

        etapas.remove().run();

        assertEquals(
                List.of(
                        "CLASIFICACION EN_PROGRESO",
                        "CLASIFICACION ERROR"
                ),
                emisor.eventos
        );

        assertEquals(
                "Ocurrió un error al clasificar los gastos",
                emisor.mensajes.get(1)
        );

        assertNull(emisor.resultado);
        assertEquals(1, emisor.cierres);

        verify(tarea).cancel(false);
    }

    @Test
    void timeoutEnviaErrorYDescartaRespuestaTardia() {

        servicio.clasificarConProgreso(request, emisor);

        emisor.timeout.run();

        inferencias.remove().run();
        etapas.remove().run();

        assertEquals(
                List.of(
                        "CLASIFICACION EN_PROGRESO",
                        "CLASIFICACION ERROR"
                ),
                emisor.eventos
        );

        assertNull(emisor.resultado);
        assertEquals(1, emisor.cierres);

        verify(tarea).cancel(false);
    }

    @Test
    void desconexionDelClienteCancelaElProgreso() {

        servicio.clasificarConProgreso(request, emisor);

        emisor.fin.run();

        etapas.remove().run();
        inferencias.remove().run();

        assertEquals(
                List.of("CLASIFICACION EN_PROGRESO"),
                emisor.eventos
        );

        assertNull(emisor.resultado);
        assertEquals(0, emisor.cierres);

        verify(tarea).cancel(false);
    }

    @Test
    void errorDelEmisorCancelaElProgreso() {

        servicio.clasificarConProgreso(request, emisor);

        emisor.error.accept(
                new IOException("Conexión interrumpida")
        );

        etapas.remove().run();
        inferencias.remove().run();

        assertEquals(
                List.of("CLASIFICACION EN_PROGRESO"),
                emisor.eventos
        );

        assertNull(emisor.resultado);

        verify(tarea).cancel(false);
    }

    @Test
    void siFallaElPrimerEnvioNoIniciaLaInferencia() {

        emisor.desconectado = true;

        servicio.clasificarConProgreso(request, emisor);

        assertTrue(inferencias.isEmpty());
        assertTrue(etapas.isEmpty());
        assertTrue(emisor.eventos.isEmpty());
        assertNull(emisor.resultado);

        verifyNoInteractions(cliente, scheduler);
    }

    @Test
    void errorDelSchedulerEnviaEstadoError() {

        doThrow(new RuntimeException("Scheduler no disponible"))
                .when(scheduler)
                .schedule(
                        any(Runnable.class),
                        any(Instant.class)
                );

        servicio.clasificarConProgreso(request, emisor);

        inferencias.remove().run();

        assertEquals(
                List.of(
                        "CLASIFICACION EN_PROGRESO",
                        "CLASIFICACION ERROR"
                ),
                emisor.eventos
        );

        assertNull(emisor.resultado);
        assertEquals(1, emisor.cierres);
    }

    private static class EmisorPrueba extends SseEmitter {

        private final List<String> eventos
                = new ArrayList<>();

        private final List<String> mensajes
                = new ArrayList<>();

        private ClasificacionTransaccionesResponse resultado;

        private Runnable timeout;
        private Runnable fin;
        private Consumer<Throwable> error;

        private int cierres;
        private boolean desconectado;

        @Override
        public void onTimeout(Runnable callback) {
            timeout = callback;
        }

        @Override
        public void onCompletion(Runnable callback) {
            fin = callback;
        }

        @Override
        public void onError(Consumer<Throwable> callback) {
            error = callback;
        }

        @Override
        public void complete() {
            cierres++;
        }

        @Override
        public void send(SseEventBuilder evento)
                throws IOException {

            if (desconectado) {
                throw new IOException("Conexión cerrada");
            }

            for (var parte : evento.build()) {

                Object dato = parte.getData();

                if (dato instanceof ProgresoAnalisisResponse progreso) {

                    eventos.add(
                            progreso.getEtapa()
                            + " "
                            + progreso.getEstado()
                    );

                    mensajes.add(progreso.getMensaje());

                } else if (dato instanceof ClasificacionTransaccionesResponse response) {

                    resultado = response;
                    eventos.add("resultado");
                }
            }
        }
    }
}
