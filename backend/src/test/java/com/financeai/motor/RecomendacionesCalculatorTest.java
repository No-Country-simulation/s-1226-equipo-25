package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecomendacionesCalculatorTest {

    private final MotorAnalisisFinanciero motor = new MotorAnalisisFinanciero();

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static TransaccionMotor tx(String descripcion, String valor) {
        return TransaccionMotor.sinClasificar(descripcion, bd(valor));
    }

    private static TransaccionMotor tx(String descripcion, String valor, String categoria) {
        return TransaccionMotor.clasificada(descripcion, bd(valor), categoria);
    }

    private MotorAnalisisFinanciero.Resultado analizar(
            String ingreso, String deuda, FrecuenciaAhorro frecuencia, TransaccionMotor... transacciones) {
        return motor.analizar(new MotorAnalisisFinanciero.Entrada(
                bd(ingreso), bd(deuda), frecuencia, List.of(transacciones)));
    }

    private static List<CatalogoRecomendaciones> codigos(MotorAnalisisFinanciero.Resultado resultado) {
        return resultado.candidatas().stream().map(RecomendacionesCalculator.Candidata::codigo).toList();
    }

    @Test
    void deuda_roja_y_gastos_superiores_ordenan_REC01_luego_REC02() {
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "50", FrecuenciaAhorro.ALTA, tx("Mercado", "1200"));
        assertEquals(List.of(CatalogoRecomendaciones.REC_01, CatalogoRecomendaciones.REC_02),
                codigos(resultado));
    }

    @Test
    void gastos_entre_90_y_100_activa_REC03() {
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "10", FrecuenciaAhorro.ALTA, tx("Mercado", "950"));
        assertEquals(List.of(CatalogoRecomendaciones.REC_03), codigos(resultado));
    }

    @Test
    void REC04_usa_variante_segun_perfil_general() {
        MotorAnalisisFinanciero.Resultado observacion =
                analizar("1000", "25", FrecuenciaAhorro.ALTA, tx("Mercado", "500"));
        assertTrue(codigos(observacion).contains(CatalogoRecomendaciones.REC_04));
        assertTrue(observacion.recomendaciones().stream()
                .anyMatch(texto -> texto.contains("Evita sumar cuotas nuevas")));

        MotorAnalisisFinanciero.Resultado riesgo =
                analizar("1000", "25", FrecuenciaAhorro.ALTA, tx("Mercado", "950"));
        assertEquals(List.of(CatalogoRecomendaciones.REC_03, CatalogoRecomendaciones.REC_04),
                codigos(riesgo));
        assertTrue(riesgo.recomendaciones().stream()
                .anyMatch(texto -> texto.contains("termina de pagar alguna de las actuales")));
    }

    @Test
    void REC05_usa_variante_segun_perfil_general() {
        MotorAnalisisFinanciero.Resultado riesgo =
                analizar("1000", "40", FrecuenciaAhorro.ALTA, tx("Mercado", "800"));
        assertEquals(List.of(CatalogoRecomendaciones.REC_01, CatalogoRecomendaciones.REC_05),
                codigos(riesgo));
        assertTrue(riesgo.recomendaciones().stream()
                .anyMatch(texto -> texto.contains("Revisa tus 3 gastos más grandes")));
    }

    @Test
    void REC06_umbral_inclusivo_10_porciento() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "100", "ocio"), tx("Mercado", "400"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_06));
    }

    @Test
    void REC06_gana_en_empate_exacto_contra_REC07() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "100", "ocio"), tx("Varios", "100", "otras"), tx("Mercado", "300"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_06));
        assertFalse(codigos(resultado).contains(CatalogoRecomendaciones.REC_07));
    }

    @Test
    void REC07_gana_si_es_mayor_que_ocios() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "100", "ocio"), tx("Varios", "150", "otras"), tx("Mercado", "250"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_07));
        assertFalse(codigos(resultado).contains(CatalogoRecomendaciones.REC_06));
    }

    @Test
    void REC09_cuenta_servicios_distintos_no_transacciones() {
        MotorAnalisisFinanciero.Resultado dosServicios = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Netflix", "50"), tx("Spotify", "50"), tx("Mercado", "400"));
        assertTrue(codigos(dosServicios).contains(CatalogoRecomendaciones.REC_09));

        MotorAnalisisFinanciero.Resultado repetido = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Netflix", "50"), tx("Netflix familiar", "50"), tx("Mercado", "400"));
        assertFalse(codigos(repetido).contains(CatalogoRecomendaciones.REC_09));
    }

    @Test
    void REC09_no_se_activa_por_servicios_ni_vivienda() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "25", FrecuenciaAhorro.BAJA,
                tx("Pago de alquiler departamento", "300"), tx("Factura de luz", "200"));
        assertFalse(codigos(resultado).contains(CatalogoRecomendaciones.REC_09));
    }

    @Test
    void REC10_es_excluyente_y_REC10C_no_se_activa() {
        MotorAnalisisFinanciero.Resultado alta = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Mercado", "500"));
        assertTrue(codigos(alta).contains(CatalogoRecomendaciones.REC_10A));
        assertFalse(codigos(alta).contains(CatalogoRecomendaciones.REC_10B));
        assertFalse(codigos(alta).contains(CatalogoRecomendaciones.REC_10C));

        MotorAnalisisFinanciero.Resultado media = analizar("1000", "10", FrecuenciaAhorro.MEDIA,
                tx("Mercado", "500"));
        assertTrue(codigos(media).contains(CatalogoRecomendaciones.REC_10B));
        assertFalse(codigos(media).contains(CatalogoRecomendaciones.REC_10A));
        assertFalse(codigos(media).contains(CatalogoRecomendaciones.REC_10C));
    }

    @Test
    void REC11_no_aparece_cuando_hay_candidatas_y_su_texto_es_literal() {
        // Con RN-003 todo En observación/En riesgo genera alguna candidata de
        // indicador, así que REC-11 (fallback) no debe aparecer junto a ellas.
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "25", FrecuenciaAhorro.ALTA, tx("Mercado", "500"));
        assertFalse(codigos(resultado).contains(CatalogoRecomendaciones.REC_11));
        assertEquals("Anota tus gastos durante un mes. "
                + "Ver en qué se va tu dinero es el primer paso para ordenarlo.",
                CatalogoRecomendaciones.REC_11.plantillaPara(PerfilFinanciero.EN_OBSERVACION));
        assertEquals("Anota tus gastos durante un mes. "
                + "Ver en qué se va tu dinero es el primer paso para ordenarlo.",
                CatalogoRecomendaciones.REC_11.plantillaPara(PerfilFinanciero.EN_RIESGO));
    }

    @Test
    void maximo_tres_recomendaciones_por_prioridad() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "50", FrecuenciaAhorro.ALTA,
                tx("Cine", "150", "ocio"), tx("Netflix", "50"), tx("Spotify", "50"),
                tx("Mercado", "950"));
        assertEquals(
                List.of(CatalogoRecomendaciones.REC_01,
                        CatalogoRecomendaciones.REC_02,
                        CatalogoRecomendaciones.REC_06),
                codigos(resultado));
    }

    @Test
    void REC08_con_ahorro_bajo_en_observacion() {
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "25", FrecuenciaAhorro.BAJA, tx("Mercado", "500"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_04));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_08));
    }

    @Test
    void REC05_en_observacion_usa_su_variante_y_texto_completo() {
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "10", FrecuenciaAhorro.ALTA, tx("Mercado", "800"));
        assertEquals(List.of(CatalogoRecomendaciones.REC_05), codigos(resultado));
        assertEquals("Tus gastos usan el 80% de tu ingreso. "
                + "Intenta bajar a 70% para que te quede más margen a fin de mes.",
                resultado.recomendaciones().get(0));
    }

    @Test
    void REC06_textos_completos_por_perfil() {
        MotorAnalisisFinanciero.Resultado saludable = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "150", "ocio"), tx("Mercado", "350"));
        assertTrue(saludable.recomendaciones().contains(
                "Ocio es el 15% de tu ingreso. Está bien disfrutar; "
                        + "si quieres ahorrar más, ese es tu margen."));

        MotorAnalisisFinanciero.Resultado riesgo = analizar("1000", "40", FrecuenciaAhorro.ALTA,
                tx("Cine", "150", "ocio"), tx("Mercado", "350"));
        assertTrue(riesgo.recomendaciones().contains(
                "Pausa por un mes parte de tu gasto en Ocio (150). "
                        + "Es lo más fácil de ajustar sin tocar lo esencial."));
    }

    @Test
    void REC06_en_observacion_ahorro_sugerido_sin_minimo_redondea_a_cero() {
        // Ocio = 100 (10% de 1000): el 10% es 10, redondeado al millar más cercano es 0.
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "25", FrecuenciaAhorro.ALTA,
                tx("Cine", "100", "ocio"), tx("Mercado", "400"));
        assertTrue(resultado.recomendaciones().contains(
                "Reduce Ocio un 10% y liberas unos 0 al mes para ahorro o deudas."));
    }

    @Test
    void REC06_en_observacion_ahorro_sugerido_redondea_a_miles() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("100000", "25", FrecuenciaAhorro.ALTA,
                tx("Cine", "20000", "ocio"), tx("Mercado", "30000"));
        assertTrue(resultado.recomendaciones().contains(
                "Reduce Ocio un 10% y liberas unos 2.000 al mes para ahorro o deudas."));
    }

    @Test
    void REC07_textos_completos_por_perfil() {
        MotorAnalisisFinanciero.Resultado saludable = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Varios", "150", "otras"), tx("Mercado", "350"));
        assertTrue(saludable.recomendaciones().contains(
                "Tienes 150 en Otras. Revisa qué hay ahí: "
                        + "conocer tus gastos te ayuda a mantener el rumbo."));

        MotorAnalisisFinanciero.Resultado observacion = analizar("1000", "25", FrecuenciaAhorro.ALTA,
                tx("Varios", "150", "otras"), tx("Mercado", "350"));
        assertTrue(observacion.recomendaciones().contains(
                "150 quedaron en Otras. Revisa esos gastos: "
                        + "suelen esconder compras chicas que suman."));

        MotorAnalisisFinanciero.Resultado riesgo = analizar("1000", "40", FrecuenciaAhorro.ALTA,
                tx("Varios", "150", "otras"), tx("Mercado", "350"));
        assertTrue(riesgo.recomendaciones().contains(
                "Revisa los 150 en Otras. Saber en qué se van te ayuda a decidir qué pausar primero."));
    }

    @Test
    void REC09_textos_completos_por_perfil() {
        MotorAnalisisFinanciero.Resultado saludable = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("NETFLIX", "50"), tx("Spötify", "50"), tx("Mercado", "400"));
        assertTrue(saludable.recomendaciones().contains(
                "Tienes 2 suscripciones por 100 al mes. Revisa si todas siguen valiendo la pena."));

        MotorAnalisisFinanciero.Resultado observacion = analizar("1000", "25", FrecuenciaAhorro.ALTA,
                tx("Netflix", "50"), tx("Spotify", "50"), tx("Mercado", "400"));
        assertTrue(observacion.recomendaciones().contains(
                "Pagas 100 al mes en suscripciones. Cancela las que no usaste en el último mes."));

        MotorAnalisisFinanciero.Resultado riesgo = analizar("1000", "40", FrecuenciaAhorro.ALTA,
                tx("Netflix", "100"), tx("Spotify", "50"), tx("Mercado", "350"));
        assertTrue(riesgo.recomendaciones().contains(
                "Pausa las suscripciones que no sean imprescindibles: hoy suman 150 al mes."));
    }

    @Test
    void REC06_bajo_el_umbral_y_sin_clasificar_y_otros_no_disparan() {
        MotorAnalisisFinanciero.Resultado bajoUmbral = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "99", "ocio"), tx("Mercado", "401"));
        assertFalse(codigos(bajoUmbral).contains(CatalogoRecomendaciones.REC_06));

        MotorAnalisisFinanciero.Resultado sinCategorias = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "200"), tx("Mercado", "300"));
        assertFalse(codigos(sinCategorias).contains(CatalogoRecomendaciones.REC_06));
        assertFalse(codigos(sinCategorias).contains(CatalogoRecomendaciones.REC_07));

        MotorAnalisisFinanciero.Resultado otros = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Varios", "200", "otros"), tx("Mercado", "300"));
        assertFalse(codigos(otros).contains(CatalogoRecomendaciones.REC_07));
        assertEquals(bd("200"), otros.resumenGastos().get("otros"));
    }

    @Test
    void categoria_cruda_entretenimiento_dispara_REC06() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "100", "Entretenimiento"), tx("Mercado", "400"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_06));
    }

    @Test
    void REC09_repetido_cuenta_un_servicio_y_suma_ambos_importes() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Netflix", "50"), tx("Netflix familiar", "50"), tx("Spotify", "50"),
                tx("Mercado", "350"));
        assertTrue(resultado.recomendaciones().contains(
                "Tienes 2 suscripciones por 150 al mes. Revisa si todas siguen valiendo la pena."));
    }

    @Test
    void REC09_una_transaccion_con_ambos_alias_no_duplica_el_importe() {
        MotorAnalisisFinanciero.Resultado resultado = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Netflix y Spotify juntos", "100"), tx("Mercado", "400"));
        assertTrue(codigos(resultado).contains(CatalogoRecomendaciones.REC_09));
        assertTrue(resultado.recomendaciones().contains(
                "Tienes 2 suscripciones por 100 al mes. Revisa si todas siguen valiendo la pena."));
    }

    @Test
    void REC06_porcentajes_fraccionarios_se_muestran_enteros() {
        MotorAnalisisFinanciero.Resultado quinceYMedio = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "155", "ocio"), tx("Mercado", "345"));
        assertTrue(quinceYMedio.recomendaciones().contains(
                "Ocio es el 16% de tu ingreso. Está bien disfrutar; "
                        + "si quieres ahorrar más, ese es tu margen."));

        MotorAnalisisFinanciero.Resultado quinceCuatro = analizar("1000", "10", FrecuenciaAhorro.ALTA,
                tx("Cine", "154", "ocio"), tx("Mercado", "346"));
        assertTrue(quinceCuatro.recomendaciones().contains(
                "Ocio es el 15% de tu ingreso. Está bien disfrutar; "
                        + "si quieres ahorrar más, ese es tu margen."));
    }

    @Test
    void REC02_exceso_con_miles_en_el_texto() {
        MotorAnalisisFinanciero.Resultado resultado =
                analizar("1000", "10", FrecuenciaAhorro.ALTA, tx("Mercado", "2150"));
        assertTrue(resultado.recomendaciones().contains(
                "Este mes gastas $1.150 más de lo que ingresa. "
                        + "Elige 1 o 2 gastos no esenciales para pausar hasta equilibrar."));
    }
}
