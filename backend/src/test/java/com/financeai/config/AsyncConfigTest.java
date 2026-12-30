package com.financeai.config;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(AsyncConfig.class)
public class AsyncConfigTest {

    @Autowired
    @Qualifier("inferenciaExecutor")
    private Executor inferenciaExecutor;

    @Autowired
    @Qualifier("progresoScheduler")
    private TaskScheduler progresoScheduler;

    @Test
    void creaInferenciaExecutor() {
        assertNotNull(inferenciaExecutor);
        assertInstanceOf(
                ThreadPoolTaskExecutor.class,
                inferenciaExecutor
        );
    }

    @Test
    void configuraInferenciaExecutorCorrectamente() {
        ThreadPoolTaskExecutor executor
                = (ThreadPoolTaskExecutor) inferenciaExecutor;

        assertEquals(5, executor.getCorePoolSize());
        assertEquals(10, executor.getMaxPoolSize());
        assertEquals(50, executor.getQueueCapacity());
        assertEquals("inferencia-", executor.getThreadNamePrefix());
    }

    @Test
    void creaProgresoScheduler() {
        assertNotNull(progresoScheduler);
        assertInstanceOf(
                ThreadPoolTaskScheduler.class,
                progresoScheduler
        );
    }

    @Test
    void configuraProgresoSchedulerCorrectamente() {
        ThreadPoolTaskScheduler scheduler
                = (ThreadPoolTaskScheduler) progresoScheduler;

        assertEquals(2, scheduler.getScheduledThreadPoolExecutor()
                .getCorePoolSize());

        assertEquals("progreso-", scheduler.getThreadNamePrefix());
    }

    @Test
    void ejecutaTareaAsincrona() throws Exception {
        CompletableFuture<String> resultado
                = CompletableFuture.supplyAsync(
                        () -> Thread.currentThread().getName(),
                        inferenciaExecutor
                );

        String nombreHilo = resultado.get(5, TimeUnit.SECONDS);

        assertTrue(nombreHilo.startsWith("inferencia-"));
    }

    @Test
    void ejecutaTareaProgramada() throws Exception {
        CompletableFuture<String> resultado
                = new CompletableFuture<>();

        progresoScheduler.schedule(
                () -> resultado.complete(
                        Thread.currentThread().getName()
                ),
                Instant.now()
        );

        String nombreHilo = resultado.get(5, TimeUnit.SECONDS);

        assertTrue(nombreHilo.startsWith("progreso-"));
    }
}
