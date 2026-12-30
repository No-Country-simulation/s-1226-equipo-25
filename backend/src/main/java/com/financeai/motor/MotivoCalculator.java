package com.financeai.motor;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Generación del motivo del perfil (RN-018): se elige el peor indicador con
 * desempate deuda &gt; gastos &gt; ahorro. El caso de los tres amarillos usa
 * MOT-04 y prevalece sobre el desempate.
 */
public class MotivoCalculator {

    /** Código MOT elegido y su texto ya interpolado. */
    public record Resultado(CatalogoMotivos codigo, String texto) {
    }

    public Resultado generar(
            PerfilCalculator.Evaluacion evaluacion,
            BigDecimal ingresoMensual,
            BigDecimal porcentajeDeuda,
            BigDecimal totalGastos) {
        Objects.requireNonNull(evaluacion, "evaluacion es obligatoria");
        Objects.requireNonNull(ingresoMensual, "ingresoMensual es obligatorio");
        Objects.requireNonNull(porcentajeDeuda, "porcentajeDeuda es obligatorio");
        Objects.requireNonNull(totalGastos, "totalGastos es obligatorio");

        CatalogoMotivos codigo = elegirCodigo(evaluacion, ingresoMensual, totalGastos);
        String texto = codigo.plantilla()
                .replace("{pct_deuda}", FormatoValores.porcentajeEntero(porcentajeDeuda))
                .replace("{pct_gasto}", FormatoValores.porcentajeEntero(evaluacion.porcentajeGasto()))
                .replace("{exceso}", FormatoValores.montoConSimbolo(totalGastos.subtract(ingresoMensual)));
        return new Resultado(codigo, texto);
    }

    private CatalogoMotivos elegirCodigo(
            PerfilCalculator.Evaluacion evaluacion, BigDecimal ingresoMensual, BigDecimal totalGastos) {
        Nivel deuda = evaluacion.deuda();
        Nivel gastos = evaluacion.gastos();
        Nivel ahorro = evaluacion.ahorro();

        if (deuda == Nivel.VERDE && gastos == Nivel.VERDE && ahorro == Nivel.VERDE) {
            return CatalogoMotivos.MOT_08;
        }
        if (deuda == Nivel.AMARILLO && gastos == Nivel.AMARILLO && ahorro == Nivel.AMARILLO) {
            return CatalogoMotivos.MOT_04;
        }
        if (deuda == Nivel.ROJO || gastos == Nivel.ROJO || ahorro == Nivel.ROJO) {
            if (deuda == Nivel.ROJO) {
                return CatalogoMotivos.MOT_01;
            }
            if (gastos == Nivel.ROJO) {
                // Borde exacto por importe: >100% del ingreso es MOT-02; (90%, 100%] es MOT-03.
                return totalGastos.compareTo(ingresoMensual) > 0
                        ? CatalogoMotivos.MOT_02
                        : CatalogoMotivos.MOT_03;
            }
            // El ahorro nunca es rojo según RN-003; no debería ocurrir.
            throw new IllegalStateException("El indicador de ahorro no puede ser rojo según RN-003");
        }
        // Sin rojos y no los tres amarillos: el peor amarillo manda.
        if (deuda == Nivel.AMARILLO) {
            return CatalogoMotivos.MOT_05;
        }
        if (gastos == Nivel.AMARILLO) {
            return CatalogoMotivos.MOT_06;
        }
        return CatalogoMotivos.MOT_07;
    }
}
