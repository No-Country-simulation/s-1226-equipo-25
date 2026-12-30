package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PerfilCalculatorTest {

    private final PerfilCalculator calculator = new PerfilCalculator();

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void deuda_bordes() {
        assertEquals(Nivel.VERDE, calculator.clasificarDeuda(bd("0")));
        assertEquals(Nivel.VERDE, calculator.clasificarDeuda(bd("19.99")));
        assertEquals(Nivel.VERDE, calculator.clasificarDeuda(bd("20")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarDeuda(bd("20.01")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarDeuda(bd("34.99")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarDeuda(bd("35")));
        assertEquals(Nivel.ROJO, calculator.clasificarDeuda(bd("35.01")));
        assertEquals(Nivel.ROJO, calculator.clasificarDeuda(bd("100")));
    }

    @Test
    void gastos_bordes() {
        assertEquals(Nivel.VERDE, calculator.clasificarGastos(bd("69.99")));
        assertEquals(Nivel.VERDE, calculator.clasificarGastos(bd("70")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarGastos(bd("70.01")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarGastos(bd("89.99")));
        assertEquals(Nivel.AMARILLO, calculator.clasificarGastos(bd("90")));
        assertEquals(Nivel.ROJO, calculator.clasificarGastos(bd("90.01")));
        assertEquals(Nivel.ROJO, calculator.clasificarGastos(bd("99.99")));
        assertEquals(Nivel.ROJO, calculator.clasificarGastos(bd("100")));
        assertEquals(Nivel.ROJO, calculator.clasificarGastos(bd("100.01")));
    }

    @Test
    void ahorro_segun_frecuencia() {
        assertEquals(Nivel.VERDE, calculator.clasificarAhorro(FrecuenciaAhorro.ALTA));
        assertEquals(Nivel.VERDE, calculator.clasificarAhorro(FrecuenciaAhorro.MEDIA));
        assertEquals(Nivel.AMARILLO, calculator.clasificarAhorro(FrecuenciaAhorro.BAJA));
    }

    @Test
    void perfil_tres_verdes_saludable() {
        assertEquals(PerfilFinanciero.SALUDABLE,
                calculator.determinarPerfil(Nivel.VERDE, Nivel.VERDE, Nivel.VERDE));
    }

    @Test
    void perfil_un_rojo_es_riesgo() {
        assertEquals(PerfilFinanciero.EN_RIESGO,
                calculator.determinarPerfil(Nivel.ROJO, Nivel.VERDE, Nivel.VERDE));
        assertEquals(PerfilFinanciero.EN_RIESGO,
                calculator.determinarPerfil(Nivel.VERDE, Nivel.ROJO, Nivel.VERDE));
        assertEquals(PerfilFinanciero.EN_RIESGO,
                calculator.determinarPerfil(Nivel.VERDE, Nivel.VERDE, Nivel.ROJO));
    }

    @Test
    void perfil_tres_amarillos_es_riesgo() {
        assertEquals(PerfilFinanciero.EN_RIESGO,
                calculator.determinarPerfil(Nivel.AMARILLO, Nivel.AMARILLO, Nivel.AMARILLO));
    }

    @Test
    void perfil_mezclas_sin_rojo_es_observacion() {
        assertEquals(PerfilFinanciero.EN_OBSERVACION,
                calculator.determinarPerfil(Nivel.AMARILLO, Nivel.VERDE, Nivel.VERDE));
        assertEquals(PerfilFinanciero.EN_OBSERVACION,
                calculator.determinarPerfil(Nivel.AMARILLO, Nivel.AMARILLO, Nivel.VERDE));
        assertEquals(PerfilFinanciero.EN_OBSERVACION,
                calculator.determinarPerfil(Nivel.VERDE, Nivel.VERDE, Nivel.AMARILLO));
    }

    @Test
    void las_27_combinaciones_siguen_RN003() {
        int saludables = 0;
        int enRiesgo = 0;
        int enObservacion = 0;
        for (Nivel deuda : Nivel.values()) {
            for (Nivel gastos : Nivel.values()) {
                for (Nivel ahorro : Nivel.values()) {
                    boolean todosVerdes = deuda == Nivel.VERDE && gastos == Nivel.VERDE && ahorro == Nivel.VERDE;
                    boolean algunRojo = deuda == Nivel.ROJO || gastos == Nivel.ROJO || ahorro == Nivel.ROJO;
                    boolean tresAmarillos = deuda == Nivel.AMARILLO && gastos == Nivel.AMARILLO && ahorro == Nivel.AMARILLO;
                    PerfilFinanciero esperado = todosVerdes
                            ? PerfilFinanciero.SALUDABLE
                            : (algunRojo || tresAmarillos)
                                    ? PerfilFinanciero.EN_RIESGO
                                    : PerfilFinanciero.EN_OBSERVACION;
                    assertEquals(esperado, calculator.determinarPerfil(deuda, gastos, ahorro),
                            deuda + "/" + gastos + "/" + ahorro);
                    switch (esperado) {
                        case SALUDABLE -> saludables++;
                        case EN_RIESGO -> enRiesgo++;
                        case EN_OBSERVACION -> enObservacion++;
                    }
                }
            }
        }
        assertEquals(1, saludables);
        assertEquals(20, enRiesgo);
        assertEquals(6, enObservacion);
    }

    @Test
    void evaluar_clasifica_gastos_por_importe_en_los_bordes() {
        assertEquals(Nivel.VERDE, evaluarGastos("699.99"));
        assertEquals(Nivel.VERDE, evaluarGastos("700"));
        assertEquals(Nivel.AMARILLO, evaluarGastos("700.01"));
        assertEquals(Nivel.AMARILLO, evaluarGastos("899.99"));
        assertEquals(Nivel.AMARILLO, evaluarGastos("900"));
        assertEquals(Nivel.ROJO, evaluarGastos("900.01"));
        assertEquals(Nivel.ROJO, evaluarGastos("1000"));
        assertEquals(Nivel.ROJO, evaluarGastos("1000.01"));
    }

    private Nivel evaluarGastos(String totalGastos) {
        return calculator.evaluar(bd("1000"), bd("10"), FrecuenciaAhorro.ALTA, bd(totalGastos)).gastos();
    }

    @Test
    void evaluar_rechaza_datos_invalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.evaluar(bd("0"), bd("10"), FrecuenciaAhorro.ALTA, bd("100")));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.evaluar(bd("1000"), bd("-0.01"), FrecuenciaAhorro.ALTA, bd("100")));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.evaluar(bd("1000"), bd("100.01"), FrecuenciaAhorro.ALTA, bd("100")));
        assertThrows(NullPointerException.class,
                () -> calculator.evaluar(null, bd("10"), FrecuenciaAhorro.ALTA, bd("100")));
        assertThrows(NullPointerException.class,
                () -> calculator.evaluar(bd("1000"), bd("10"), null, bd("100")));
    }

    @Test
    void evaluacion_rechaza_estados_inconsistentes() {
        assertThrows(IllegalArgumentException.class, () -> new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.VERDE, Nivel.VERDE, PerfilFinanciero.EN_RIESGO, bd("50")));
        assertThrows(IllegalArgumentException.class, () -> new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.VERDE, Nivel.ROJO, PerfilFinanciero.EN_RIESGO, bd("50")));
        assertThrows(NullPointerException.class, () -> new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.VERDE, Nivel.VERDE, PerfilFinanciero.SALUDABLE, null));
    }

    @Test
    void evaluacion_acepta_porcentaje_coherente_con_el_nivel() {
        PerfilCalculator.Evaluacion evaluacion = new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.VERDE, Nivel.VERDE, PerfilFinanciero.SALUDABLE, bd("50"));
        assertEquals(bd("50"), evaluacion.porcentajeGasto());
    }

    @Test
    void evaluacion_rechaza_porcentaje_incoherente_con_el_nivel() {
        // 50% de gasto es verde, pero el nivel declarado es amarillo.
        assertThrows(IllegalArgumentException.class, () -> new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.AMARILLO, Nivel.VERDE, PerfilFinanciero.EN_OBSERVACION, bd("50")));
        // 95% de gasto es rojo, pero el nivel declarado es verde.
        assertThrows(IllegalArgumentException.class, () -> new PerfilCalculator.Evaluacion(
                Nivel.VERDE, Nivel.VERDE, Nivel.VERDE, PerfilFinanciero.SALUDABLE, bd("95")));
    }

    @Test
    void evaluar_calcula_porcentaje_gasto_y_perfil() {
        PerfilCalculator.Evaluacion evaluacion = calculator.evaluar(
                bd("2000"), bd("10"), FrecuenciaAhorro.ALTA, bd("800"));
        assertEquals(0, evaluacion.porcentajeGasto().compareTo(bd("40")));
        assertEquals(PerfilFinanciero.SALUDABLE, evaluacion.perfil());
    }
}
