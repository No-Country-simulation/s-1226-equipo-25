package com.financeai.motor;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

/** Cálculo de semáforos y perfil según RN-003. */
public class PerfilCalculator {

    private static final BigDecimal DEUDA_VERDE_MAX = new BigDecimal("20");
    private static final BigDecimal DEUDA_AMARILLA_MAX = new BigDecimal("35");
    private static final BigDecimal GASTO_VERDE_MAX = new BigDecimal("70");
    private static final BigDecimal GASTO_AMARILLO_MAX = new BigDecimal("90");
    private static final BigDecimal CIEN = new BigDecimal("100");

    /** Resultado de evaluar los tres indicadores y el perfil. */
    public record Evaluacion(
            Nivel deuda,
            Nivel gastos,
            Nivel ahorro,
            PerfilFinanciero perfil,
            BigDecimal porcentajeGasto) {

        public Evaluacion {
            Objects.requireNonNull(deuda, "deuda es obligatoria");
            Objects.requireNonNull(gastos, "gastos es obligatorio");
            Objects.requireNonNull(ahorro, "ahorro es obligatorio");
            Objects.requireNonNull(perfil, "perfil es obligatorio");
            Objects.requireNonNull(porcentajeGasto, "porcentajeGasto es obligatorio");
            if (porcentajeGasto.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("El porcentaje de gasto no puede ser negativo");
            }
            if (ahorro == Nivel.ROJO) {
                throw new IllegalArgumentException("El indicador de ahorro no puede ser rojo según RN-003");
            }
            Nivel gastosEsperado = PerfilCalculator.clasificarGastos(porcentajeGasto);
            if (gastosEsperado != gastos) {
                throw new IllegalArgumentException(
                        "El nivel de gastos " + gastos + " no coincide con el porcentaje de gasto "
                                + porcentajeGasto + "; se esperaba " + gastosEsperado);
            }
            PerfilFinanciero perfilEsperado = PerfilCalculator.determinarPerfil(deuda, gastos, ahorro);
            if (perfilEsperado != perfil) {
                throw new IllegalArgumentException(
                        "El perfil " + perfil + " no coincide con los indicadores; se esperaba " + perfilEsperado);
            }
        }
    }

    /** Deuda: verde hasta 20% inclusive; amarillo hasta 35% inclusive; rojo mayor a 35%. */
    public Nivel clasificarDeuda(BigDecimal porcentajeDeuda) {
        Objects.requireNonNull(porcentajeDeuda, "porcentajeDeuda es obligatorio");
        if (porcentajeDeuda.compareTo(DEUDA_VERDE_MAX) <= 0) {
            return Nivel.VERDE;
        }
        if (porcentajeDeuda.compareTo(DEUDA_AMARILLA_MAX) <= 0) {
            return Nivel.AMARILLO;
        }
        return Nivel.ROJO;
    }

    /** Gastos/ingreso: verde hasta 70% inclusive; amarillo hasta 90% inclusive; rojo mayor a 90%. */
    public static Nivel clasificarGastos(BigDecimal porcentajeGasto) {
        Objects.requireNonNull(porcentajeGasto, "porcentajeGasto es obligatorio");
        if (porcentajeGasto.compareTo(GASTO_VERDE_MAX) <= 0) {
            return Nivel.VERDE;
        }
        if (porcentajeGasto.compareTo(GASTO_AMARILLO_MAX) <= 0) {
            return Nivel.AMARILLO;
        }
        return Nivel.ROJO;
    }

    /**
     * Clasifica gastos/ingreso desde los importes, con comparación exacta por
     * multiplicación cruzada (sin dividir): no depende de la precisión del
     * porcentaje calculado y es exacta en los bordes 70%, 90% y 100%.
     */
    public static Nivel clasificarGastosPorImporte(BigDecimal totalGastos, BigDecimal ingresoMensual) {
        Objects.requireNonNull(totalGastos, "totalGastos es obligatorio");
        Objects.requireNonNull(ingresoMensual, "ingresoMensual es obligatorio");
        if (ingresoMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El ingreso mensual debe ser mayor a cero");
        }
        BigDecimal totalPorCien = totalGastos.multiply(CIEN);
        if (totalPorCien.compareTo(ingresoMensual.multiply(GASTO_VERDE_MAX)) <= 0) {
            return Nivel.VERDE;
        }
        if (totalPorCien.compareTo(ingresoMensual.multiply(GASTO_AMARILLO_MAX)) <= 0) {
            return Nivel.AMARILLO;
        }
        return Nivel.ROJO;
    }

    public Nivel clasificarAhorro(FrecuenciaAhorro frecuenciaAhorro) {
        Objects.requireNonNull(frecuenciaAhorro, "frecuenciaAhorro es obligatoria");
        return frecuenciaAhorro.nivelIndicador();
    }

    /**
     * Saludable: los tres verdes. En riesgo: cualquier rojo o los tres amarillos.
     * En observación: cualquier otro caso.
     */
    public static PerfilFinanciero determinarPerfil(Nivel deuda, Nivel gastos, Nivel ahorro) {
        Objects.requireNonNull(deuda, "deuda es obligatoria");
        Objects.requireNonNull(gastos, "gastos es obligatorio");
        Objects.requireNonNull(ahorro, "ahorro es obligatorio");
        if (deuda == Nivel.VERDE && gastos == Nivel.VERDE && ahorro == Nivel.VERDE) {
            return PerfilFinanciero.SALUDABLE;
        }
        boolean algunRojo = deuda == Nivel.ROJO || gastos == Nivel.ROJO || ahorro == Nivel.ROJO;
        boolean losTresAmarillos =
                deuda == Nivel.AMARILLO && gastos == Nivel.AMARILLO && ahorro == Nivel.AMARILLO;
        if (algunRojo || losTresAmarillos) {
            return PerfilFinanciero.EN_RIESGO;
        }
        return PerfilFinanciero.EN_OBSERVACION;
    }

    /** Evalúa los tres indicadores a partir de los datos de entrada del análisis. */
    public Evaluacion evaluar(
            BigDecimal ingresoMensual,
            BigDecimal porcentajeDeuda,
            FrecuenciaAhorro frecuenciaAhorro,
            BigDecimal totalGastos) {
        Objects.requireNonNull(ingresoMensual, "ingresoMensual es obligatorio");
        Objects.requireNonNull(porcentajeDeuda, "porcentajeDeuda es obligatorio");
        Objects.requireNonNull(frecuenciaAhorro, "frecuenciaAhorro es obligatoria");
        Objects.requireNonNull(totalGastos, "totalGastos es obligatorio");
        if (ingresoMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El ingreso mensual debe ser mayor a cero");
        }
        if (porcentajeDeuda.compareTo(BigDecimal.ZERO) < 0
                || porcentajeDeuda.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException("El nivel de endeudamiento debe estar entre 0 y 100");
        }
        if (totalGastos.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El total de gastos no puede ser negativo");
        }
        // El porcentaje se calcula con alta precisión solo para mostrar/interpolar;
        // la clasificación usa la comparación exacta por importe.
        BigDecimal porcentajeGasto =
                totalGastos.multiply(CIEN).divide(ingresoMensual, MathContext.DECIMAL128);
        Nivel deuda = clasificarDeuda(porcentajeDeuda);
        Nivel gastos = clasificarGastosPorImporte(totalGastos, ingresoMensual);
        Nivel ahorro = clasificarAhorro(frecuenciaAhorro);
        PerfilFinanciero perfil = determinarPerfil(deuda, gastos, ahorro);
        return new Evaluacion(deuda, gastos, ahorro, perfil, porcentajeGasto);
    }
}
