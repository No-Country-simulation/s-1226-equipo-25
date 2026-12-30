package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MotorAnalisisFinancieroTest {

    private final MotorAnalisisFinanciero motor = new MotorAnalisisFinanciero();

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static TransaccionMotor tx(String descripcion, String valor) {
        return TransaccionMotor.sinClasificar(descripcion, bd(valor));
    }

    @Test
    void entrada_rechaza_ingreso_cero_o_negativo() {
        assertThrows(IllegalArgumentException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("0"), bd("10"), FrecuenciaAhorro.ALTA, List.of(tx("Mercado", "100"))));
        assertThrows(IllegalArgumentException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("-5"), bd("10"), FrecuenciaAhorro.ALTA, List.of(tx("Mercado", "100"))));
    }

    @Test
    void entrada_rechaza_endeudamiento_fuera_de_rango() {
        assertThrows(IllegalArgumentException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("-0.01"), FrecuenciaAhorro.ALTA, List.of(tx("Mercado", "100"))));
        assertThrows(IllegalArgumentException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("100.01"), FrecuenciaAhorro.ALTA, List.of(tx("Mercado", "100"))));
    }

    @Test
    void entrada_rechaza_lista_vacia_nula_o_con_nulos() {
        assertThrows(IllegalArgumentException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("10"), FrecuenciaAhorro.ALTA, List.of()));
        assertThrows(NullPointerException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("10"), FrecuenciaAhorro.ALTA, null));
        assertThrows(NullPointerException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("10"), FrecuenciaAhorro.ALTA, Arrays.asList(tx("Mercado", "100"), null)));
        assertThrows(NullPointerException.class, () -> new MotorAnalisisFinanciero.Entrada(
                bd("1000"), bd("10"), null, List.of(tx("Mercado", "100"))));
    }

    @Test
    void transaccion_rechaza_descripcion_vacia_e_importes_invalidos() {
        assertThrows(IllegalArgumentException.class, () -> tx("  ", "100"));
        assertThrows(IllegalArgumentException.class, () -> tx("Mercado", "0"));
        assertThrows(IllegalArgumentException.class, () -> tx("Mercado", "-1"));
        assertThrows(NullPointerException.class,
                () -> TransaccionMotor.sinClasificar(null, bd("100")));
        assertThrows(NullPointerException.class,
                () -> TransaccionMotor.sinClasificar("Mercado", null));
    }

    @Test
    void frecuencia_desde_texto_acepta_formatos_y_rechaza_invalidos() {
        assertEquals(FrecuenciaAhorro.ALTA, FrecuenciaAhorro.desdeTexto("Alta"));
        assertEquals(FrecuenciaAhorro.ALTA, FrecuenciaAhorro.desdeTexto("ALTA"));
        assertEquals(FrecuenciaAhorro.MEDIA, FrecuenciaAhorro.desdeTexto(" media "));
        assertEquals(FrecuenciaAhorro.BAJA, FrecuenciaAhorro.desdeTexto("Baja"));
        assertThrows(IllegalArgumentException.class, () -> FrecuenciaAhorro.desdeTexto("siempre"));
        assertThrows(IllegalArgumentException.class, () -> FrecuenciaAhorro.desdeTexto(""));
        assertThrows(IllegalArgumentException.class, () -> FrecuenciaAhorro.desdeTexto(null));
    }

    @Test
    void contexto_rechaza_nulos_e_inconsistencias() {
        assertThrows(NullPointerException.class, () -> new RecomendacionesCalculator.Contexto(
                null, Nivel.VERDE, Nivel.VERDE, FrecuenciaAhorro.ALTA,
                bd("1000"), bd("10"), bd("50"), bd("500"),
                Map.of("sin_clasificar", bd("500")), List.of(tx("Mercado", "500"))));
        // Perfil que no surge de los niveles (verde/verde/alta es Saludable).
        assertThrows(IllegalArgumentException.class, () -> new RecomendacionesCalculator.Contexto(
                PerfilFinanciero.EN_RIESGO, Nivel.VERDE, Nivel.VERDE, FrecuenciaAhorro.ALTA,
                bd("1000"), bd("10"), bd("50"), bd("500"),
                Map.of("sin_clasificar", bd("500")), List.of(tx("Mercado", "500"))));
        // El resumen no suma el total informado.
        assertThrows(IllegalArgumentException.class, () -> new RecomendacionesCalculator.Contexto(
                PerfilFinanciero.SALUDABLE, Nivel.VERDE, Nivel.VERDE, FrecuenciaAhorro.ALTA,
                bd("1000"), bd("10"), bd("50"), bd("500"),
                Map.of("sin_clasificar", bd("400")), List.of(tx("Mercado", "500"))));
        // El porcentaje de gasto no coincide con total/ingreso (500/1000 = 50, no 40).
        assertThrows(IllegalArgumentException.class, () -> new RecomendacionesCalculator.Contexto(
                PerfilFinanciero.SALUDABLE, Nivel.VERDE, Nivel.VERDE, FrecuenciaAhorro.ALTA,
                bd("1000"), bd("10"), bd("40"), bd("500"),
                Map.of("sin_clasificar", bd("500")), List.of(tx("Mercado", "500"))));
    }

    @Test
    void resultado_devuelve_resumen_inmodificable() {
        MotorAnalisisFinanciero.Resultado resultado = motor.analizar(
                new MotorAnalisisFinanciero.Entrada(
                        bd("1000"), bd("10"), FrecuenciaAhorro.ALTA, List.of(tx("Mercado", "500"))));
        assertThrows(UnsupportedOperationException.class,
                () -> resultado.resumenGastos().put("ocio", bd("1")));
    }
}
