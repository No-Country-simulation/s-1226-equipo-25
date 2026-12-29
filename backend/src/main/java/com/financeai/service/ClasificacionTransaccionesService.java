package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.dto.ProgresoAnalisisResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@Service
public class ClasificacionTransaccionesService {

    private static final long DURACION_ETAPA_SEGUNDOS = 1L;

    private final InferenciaAiClient inferenciaAiClient;
    private final Executor inferenciaExecutor;
    private final TaskScheduler progresoScheduler;

    public ClasificacionTransaccionesService(
            InferenciaAiClient inferenciaAiClient,
            @Qualifier("inferenciaExecutor") Executor inferenciaExecutor,
            @Qualifier("progresoScheduler") TaskScheduler progresoScheduler
    ) {
        this.inferenciaAiClient = inferenciaAiClient;
        this.inferenciaExecutor = inferenciaExecutor;
        this.progresoScheduler = progresoScheduler;
    }

    public ClasificacionTransaccionesResponse clasificar(
            ClasificacionTransaccionesRequest request
    ) {
        return inferenciaAiClient.clasificar(request);
    }

    public void clasificarConProgreso(
            ClasificacionTransaccionesRequest request,
            SseEmitter emitter
    ) {
        ContextoProgreso contexto = new ContextoProgreso(emitter);

        try {
            contexto.enviarProgreso(
                    "EN_PROGRESO",
                    "Clasificando gastos"
            );

            CompletableFuture<ClasificacionTransaccionesResponse> resultado
                    = CompletableFuture.supplyAsync(
                            () -> clasificar(request),
                            inferenciaExecutor
                    );

            resultado.whenComplete((response, error) -> {
                if (error != null) {
                    contexto.gestionarError(error);
                }
            });

            CompletableFuture<Void> progresoVisual
                    = contexto.programarEspera();

            progresoVisual.whenComplete((progreso, error) -> {
                if (error != null) {
                    contexto.gestionarError(error);
                }
            });

            resultado.thenCombine(
                    progresoVisual,
                    (response, progreso) -> response
            ).whenComplete((response, error) -> {
                if (error != null) {
                    contexto.gestionarError(error);
                } else {
                    contexto.finalizar(response);
                }
            });

        } catch (IOException e) {
            contexto.gestionarError(e);
        }
    }

    private class ContextoProgreso {

        private final SseEmitter emitter;

        private ScheduledFuture<?> tarea;
        private CompletableFuture<Void> progresoVisual;

        private boolean cerrado = false;

        private ContextoProgreso(SseEmitter emitter) {
            this.emitter = emitter;

            emitter.onCompletion(this::cancelar);

            emitter.onError(error -> cancelar());

            emitter.onTimeout(()
                    -> gestionarError(
                            new TimeoutException(
                                    "Tiempo de clasificación agotado"
                            )
                    )
            );
        }

        private synchronized CompletableFuture<Void> programarEspera() {

            if (cerrado) {
                CompletableFuture<Void> cancelado
                        = new CompletableFuture<>();

                cancelado.cancel(false);

                return cancelado;
            }

            progresoVisual = new CompletableFuture<>();

            try {
                tarea = progresoScheduler.schedule(() -> {
                    synchronized (ContextoProgreso.this) {
                        if (!cerrado) {
                            progresoVisual.complete(null);
                        }
                    }
                }, Instant.now().plusSeconds(DURACION_ETAPA_SEGUNDOS));

            } catch (Exception e) {
                progresoVisual.completeExceptionally(e);
            }

            return progresoVisual;
        }

        private synchronized void enviarProgreso(
                String estado,
                String mensaje
        ) throws IOException {

            if (cerrado) {
                return;
            }

            ProgresoAnalisisResponse progreso
                    = new ProgresoAnalisisResponse();

            progreso.setEtapa("CLASIFICACION");
            progreso.setEstado(estado);
            progreso.setMensaje(mensaje);

            emitter.send(
                    SseEmitter.event()
                            .name("progreso")
                            .data(progreso)
            );
        }

        private synchronized void finalizar(
                ClasificacionTransaccionesResponse response
        ) {
            if (cerrado) {
                return;
            }

            try {
                enviarProgreso(
                        "COMPLETADO",
                        "Gastos clasificados correctamente"
                );

                emitter.send(
                        SseEmitter.event()
                                .name("resultado")
                                .data(response)
                );

                cancelar();
                emitter.complete();

            } catch (IOException e) {
                gestionarError(e);
            }
        }

        private synchronized void gestionarError(Throwable error) {

            if (cerrado) {
                return;
            }

            log.error("Error durante la clasificación", error);

            try {
                enviarProgreso(
                        "ERROR",
                        "Ocurrió un error al clasificar los gastos"
                );

            } catch (IOException | IllegalStateException e) {
                log.warn("No se pudo notificar el error al cliente", e);
                cancelar();
                return;
            }

            cancelar();
            emitter.complete();
        }

        private synchronized void cancelar() {

            if (cerrado) {
                return;
            }

            cerrado = true;

            if (tarea != null) {
                tarea.cancel(false);
            }

            if (progresoVisual != null) {
                progresoVisual.cancel(false);
            }
        }
    }
}
