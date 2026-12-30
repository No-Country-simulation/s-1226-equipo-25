package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MotivoCalculatorTest {

    private final PerfilCalculator perfilCalculator = new PerfilCalculator();
    private final MotivoCalculator motivoCalculator = new MotivoCalculator();

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private MotivoCalculator.Resultado motivo(
            String ingreso, String deuda, FrecuenciaAhorro frecuencia, String totalGastos) {
        PerfilCalculator.Evaluacion evaluacion = perfilCalculator.evaluar(
                bd(ingreso), bd(deuda), frecuencia, bd(totalGastos));
        return motivoCalculator.generar(evaluacion, bd(ingreso), bd(deuda), bd(totalGastos));
    }

    @Test
    void tres_verdes_es_MOT08_literal() {
        MotivoCalculator.Resultado resultado = motivo("2000", "10", FrecuenciaAhorro.ALTA, "800");
        assertEquals(CatalogoMotivos.MOT_08, resultado.codigo());
        assertEquals("Estás Saludable: gastas el 40% de tu ingreso y tus deudas son bajas.",
                resultado.texto());
    }

    @Test
    void tres_amarillos_es_MOT04() {
        MotivoCalculator.Resultado resultado = motivo("1000", "25", FrecuenciaAhorro.BAJA, "800");
        assertEquals(CatalogoMotivos.MOT_04, resultado.codigo());
        assertEquals("Estás En riesgo porque tus gastos, tus deudas y tu ahorro están en zona de alerta.",
                resultado.texto());
    }

    @Test
    void deuda_roja_gana_el_desempate() {
        MotivoCalculator.Resultado resultado = motivo("1000", "40", FrecuenciaAhorro.ALTA, "1200");
        assertEquals(CatalogoMotivos.MOT_01, resultado.codigo());
        assertEquals("Estás En riesgo porque el 40% de tu ingreso va a pagar deudas.", resultado.texto());
    }

    @Test
    void gastos_superiores_al_ingreso_es_MOT02_con_exceso() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.ALTA, "1150");
        assertEquals(CatalogoMotivos.MOT_02, resultado.codigo());
        assertEquals("Estás En riesgo porque este mes tus gastos superan tu ingreso en $150.",
                resultado.texto());
    }

    @Test
    void gastos_mayor_a_90_hasta_100_es_MOT03() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.ALTA, "950");
        assertEquals(CatalogoMotivos.MOT_03, resultado.codigo());
        assertEquals("Estás En riesgo porque tus gastos ocupan el 95% de tu ingreso.", resultado.texto());
    }

    @Test
    void deuda_amarilla_sola_es_MOT05() {
        MotivoCalculator.Resultado resultado = motivo("1000", "25", FrecuenciaAhorro.ALTA, "500");
        assertEquals(CatalogoMotivos.MOT_05, resultado.codigo());
    }

    @Test
    void gastos_amarillos_solos_es_MOT06() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.ALTA, "800");
        assertEquals(CatalogoMotivos.MOT_06, resultado.codigo());
    }

    @Test
    void desempate_amarillo_deuda_gana_a_ahorro() {
        // Deuda y ahorro amarillos, gastos verde: manda la deuda (MOT-05).
        MotivoCalculator.Resultado resultado = motivo("1000", "25", FrecuenciaAhorro.BAJA, "500");
        assertEquals(CatalogoMotivos.MOT_05, resultado.codigo());
    }

    @Test
    void desempate_amarillo_gastos_gana_a_ahorro() {
        // Gastos y ahorro amarillos, deuda verde: manda gastos (MOT-06).
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.BAJA, "800");
        assertEquals(CatalogoMotivos.MOT_06, resultado.codigo());
    }

    @Test
    void gastos_exactamente_100_porciento_es_MOT03() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.ALTA, "1000");
        assertEquals(CatalogoMotivos.MOT_03, resultado.codigo());
        assertEquals("Estás En riesgo porque tus gastos ocupan el 100% de tu ingreso.", resultado.texto());
    }

    @Test
    void exceso_con_miles_se_formatea_con_punto() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.ALTA, "2150");
        assertEquals(CatalogoMotivos.MOT_02, resultado.codigo());
        assertEquals("Estás En riesgo porque este mes tus gastos superan tu ingreso en $1.150.",
                resultado.texto());
    }

    @Test
    void ahorro_bajo_solo_es_MOT07() {
        MotivoCalculator.Resultado resultado = motivo("1000", "10", FrecuenciaAhorro.BAJA, "500");
        assertEquals(CatalogoMotivos.MOT_07, resultado.codigo());
        assertEquals("Estás En observación porque ahorras con poca frecuencia.", resultado.texto());
    }
}
