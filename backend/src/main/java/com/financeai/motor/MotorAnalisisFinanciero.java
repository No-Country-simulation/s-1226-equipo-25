package com.financeai.motor;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Motor determinístico de análisis financiero (E2-6): perfil RN-003, motivo
 * RN-018 y recomendaciones RN-017. Clase pura, sin dependencias de Spring ni
 * de servicios externos.
 */
@Component
public class MotorAnalisisFinanciero {

    private final PerfilCalculator perfilCalculator;
    private final MotivoCalculator motivoCalculator;
    private final ResumenGastosCalculator resumenGastosCalculator;
    private final RecomendacionesCalculator recomendacionesCalculator;

    @Autowired
    public MotorAnalisisFinanciero() {
        this(new PerfilCalculator(), new MotivoCalculator(),
                new ResumenGastosCalculator(), new RecomendacionesCalculator());
    }

    public MotorAnalisisFinanciero(
            PerfilCalculator perfilCalculator,
            MotivoCalculator motivoCalculator,
            ResumenGastosCalculator resumenGastosCalculator,
            RecomendacionesCalculator recomendacionesCalculator) {
        this.perfilCalculator = Objects.requireNonNull(perfilCalculator);
        this.motivoCalculator = Objects.requireNonNull(motivoCalculator);
        this.resumenGastosCalculator = Objects.requireNonNull(resumenGastosCalculator);
        this.recomendacionesCalculator = Objects.requireNonNull(recomendacionesCalculator);
    }

    /** Entrada del motor: datos del análisis y transacciones (clasificadas o no). */
    public record Entrada(
            BigDecimal ingresoMensual,
            BigDecimal nivelEndeudamiento,
            FrecuenciaAhorro frecuenciaAhorro,
            List<TransaccionMotor> transacciones) {

        public Entrada {
            Objects.requireNonNull(ingresoMensual, "ingresoMensual es obligatorio");
            Objects.requireNonNull(nivelEndeudamiento, "nivelEndeudamiento es obligatorio");
            Objects.requireNonNull(frecuenciaAhorro, "frecuenciaAhorro es obligatoria");
            Objects.requireNonNull(transacciones, "transacciones es obligatoria");
            if (ingresoMensual.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El ingreso mensual debe ser mayor a cero");
            }
            if (nivelEndeudamiento.compareTo(BigDecimal.ZERO) < 0
                    || nivelEndeudamiento.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("El nivel de endeudamiento debe estar entre 0 y 100");
            }
            if (transacciones.isEmpty()) {
                throw new IllegalArgumentException("Se requiere al menos una transacción");
            }
            transacciones = List.copyOf(transacciones);
        }
    }

    /** Resultado completo del motor, listo para mapear al contrato v1.1. */
    public record Resultado(
            PerfilFinanciero perfil,
            CatalogoMotivos codigoMotivo,
            String motivo,
            Map<String, BigDecimal> resumenGastos,
            BigDecimal totalGastos,
            BigDecimal porcentajeGasto,
            List<String> recomendaciones,
            List<RecomendacionesCalculator.Candidata> candidatas) {

        public Resultado {
            Objects.requireNonNull(perfil, "perfil es obligatorio");
            Objects.requireNonNull(codigoMotivo, "codigoMotivo es obligatorio");
            Objects.requireNonNull(motivo, "motivo es obligatorio");
            Objects.requireNonNull(resumenGastos, "resumenGastos es obligatorio");
            Objects.requireNonNull(totalGastos, "totalGastos es obligatorio");
            Objects.requireNonNull(porcentajeGasto, "porcentajeGasto es obligatorio");
            Objects.requireNonNull(recomendaciones, "recomendaciones es obligatoria");
            Objects.requireNonNull(candidatas, "candidatas es obligatoria");
            resumenGastos = Collections.unmodifiableMap(new LinkedHashMap<>(resumenGastos));
            recomendaciones = List.copyOf(recomendaciones);
            candidatas = List.copyOf(candidatas);
        }
    }

    public Resultado analizar(Entrada entrada) {
        Objects.requireNonNull(entrada, "entrada es obligatoria");

        BigDecimal totalGastos = entrada.transacciones().stream()
                .map(TransaccionMotor::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PerfilCalculator.Evaluacion evaluacion = perfilCalculator.evaluar(
                entrada.ingresoMensual(),
                entrada.nivelEndeudamiento(),
                entrada.frecuenciaAhorro(),
                totalGastos);

        MotivoCalculator.Resultado motivo = motivoCalculator.generar(
                evaluacion, entrada.ingresoMensual(), entrada.nivelEndeudamiento(), totalGastos);

        Map<String, BigDecimal> resumen = resumenGastosCalculator.resumir(entrada.transacciones());

        List<RecomendacionesCalculator.Candidata> candidatas = recomendacionesCalculator.generar(
                new RecomendacionesCalculator.Contexto(
                        evaluacion.perfil(),
                        evaluacion.deuda(),
                        evaluacion.gastos(),
                        entrada.frecuenciaAhorro(),
                        entrada.ingresoMensual(),
                        entrada.nivelEndeudamiento(),
                        evaluacion.porcentajeGasto(),
                        totalGastos,
                        resumen,
                        entrada.transacciones()));

        List<String> recomendaciones = candidatas.stream()
                .map(RecomendacionesCalculator.Candidata::texto)
                .toList();

        return new Resultado(
                evaluacion.perfil(),
                motivo.codigo(),
                motivo.texto(),
                resumen,
                totalGastos,
                evaluacion.porcentajeGasto(),
                recomendaciones,
                candidatas);
    }
}
