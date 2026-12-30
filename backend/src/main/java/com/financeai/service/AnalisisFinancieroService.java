package com.financeai.service;

import com.financeai.client.InferenciaAiClient;
import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.ProgresoAnalisisResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledFuture;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@Service
public class AnalisisFinancieroService {

    private static final long DURACION_ETAPA = 1L;

    private final InferenciaAiClient inferenciaAiClient;
    private final Executor inferenciaExecutor;
    private final TaskScheduler progresoScheduler;

    public AnalisisFinancieroService(
            InferenciaAiClient inferenciaAiClient,
            @Qualifier("inferenciaExecutor") Executor inferenciaExecutor,
            @Qualifier("progresoScheduler") TaskScheduler progresoScheduler
    ) {
        this.inferenciaAiClient = inferenciaAiClient;
        this.inferenciaExecutor = inferenciaExecutor;
        this.progresoScheduler = progresoScheduler;
    }

    public AnalisisFinancieroResponse analizar(
            AnalisisFinancieroRequest request
    ) {
        return inferenciaAiClient.predecir(request);
    }

    public void analizarConProgreso(
            AnalisisFinancieroRequest request,
            SseEmitter emitter
    ) {
        ContextoProgreso contexto = new ContextoProgreso(emitter);

        try {
            contexto.enviarProgreso(
                    "CLASIFICACION",
                    "EN_PROGRESO",
                    "Clasificando gastos"
            );

            CompletableFuture<AnalisisFinancieroResponse> resultado
                    = CompletableFuture.supplyAsync(
                            () -> analizar(request),
                            inferenciaExecutor
                    );

            resultado.whenComplete((response, error) -> {
                if (error != null) {
                    contexto.gestionarError(error);
                }
            });

            CompletableFuture<Void> progresoVisual
                    = simularProgreso(contexto);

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

    private CompletableFuture<Void> simularProgreso(
            ContextoProgreso contexto
    ) {
        return contexto.programarEtapa(() -> {
            contexto.enviarProgreso(
                    "CLASIFICACION",
                    "COMPLETADO",
                    "Gastos clasificados"
            );

            contexto.enviarProgreso(
                    "INDICADORES",
                    "EN_PROGRESO",
                    "Calculando indicadores"
            );

        }).thenCompose(ignorado
                -> contexto.programarEtapa(() -> {
                    contexto.enviarProgreso(
                            "INDICADORES",
                            "COMPLETADO",
                            "Indicadores calculados"
                    );

                    contexto.enviarProgreso(
                            "RECOMENDACIONES",
                            "EN_PROGRESO",
                            "Generando recomendaciones"
                    );
                })
        ).thenCompose(ignorado
                -> contexto.programarEtapa(() -> {
                })
        );
    }

    @FunctionalInterface
    private interface EtapaAccion {

        void ejecutar() throws IOException;
    }

    private class ContextoProgreso {

        private String etapaActual = "CLASIFICACION";

        private final SseEmitter emitter;

        private final List<ScheduledFuture<?>> tareas
                = new ArrayList<>();

        private final List<CompletableFuture<Void>> etapas
                = new ArrayList<>();

        private boolean cerrado = false;

        private ContextoProgreso(SseEmitter emitter) {
            this.emitter = emitter;

            emitter.onCompletion(this::cancelar);
            emitter.onError(error -> cancelar());

            emitter.onTimeout(()
                    -> gestionarError(
                            new java.util.concurrent.TimeoutException(
                                    "Tiempo de análisis agotado"
                            )
                    )
            );
        }

        private synchronized CompletableFuture<Void> programarEtapa(
                EtapaAccion accion
        ) {
            CompletableFuture<Void> future
                    = new CompletableFuture<>();

            if (cerrado) {
                future.cancel(false);
                return future;
            }

            etapas.add(future);

            try {
                ScheduledFuture<?> tarea
                        = progresoScheduler.schedule(() -> {

                            synchronized (this) {

                                if (cerrado) {
                                    future.cancel(false);
                                    return;
                                }

                                try {
                                    accion.ejecutar();
                                    future.complete(null);

                                } catch (IOException e) {
                                    future.completeExceptionally(e);
                                }
                            }

                        }, Instant.now().plusSeconds(DURACION_ETAPA));

                tareas.add(tarea);

            } catch (Exception e) {
                future.completeExceptionally(e);
            }

            return future;
        }

        private synchronized void enviarProgreso(
                String etapa,
                String estado,
                String mensaje
        ) throws IOException {

            if (cerrado) {
                return;
            }

            ProgresoAnalisisResponse progreso
                    = new ProgresoAnalisisResponse();

            progreso.setEtapa(etapa);
            progreso.setEstado(estado);
            progreso.setMensaje(mensaje);

            emitter.send(
                    SseEmitter.event()
                            .name("progreso")
                            .data(progreso)
            );

            etapaActual = etapa;
        }

        private synchronized void finalizar(
                AnalisisFinancieroResponse response
        ) {
            if (cerrado) {
                return;
            }

            try {
                enviarProgreso(
                        "RECOMENDACIONES",
                        "COMPLETADO",
                        "Recomendaciones generadas"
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

            log.error("Error durante el análisis", error);

            try {
                enviarProgreso(
                        etapaActual,
                        "ERROR",
                        "Ocurrió un error al procesar el análisis"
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

            tareas.forEach(tarea -> tarea.cancel(false));
            etapas.forEach(etapa -> etapa.cancel(false));
        }
    }
}
