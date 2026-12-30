package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ResumenGastosCalculatorTest {

    private final ResumenGastosCalculator calculator = new ResumenGastosCalculator();

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void fusiona_categorias_que_difieren_en_mayusculas_y_tildes() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Mercado", bd("100"), "Alimentación"),
                TransaccionMotor.clasificada("Verdulería", bd("50"), "alimentacion ")));
        assertEquals(bd("150"), resumen.get("alimentacion"));
    }

    @Test
    void mapea_entretenimiento_a_ocio() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Cine", bd("80"), "Entretenimiento")));
        assertEquals(bd("80"), resumen.get("ocio"));
    }

    @Test
    void sin_categoria_va_a_sin_clasificar() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.sinClasificar("Mercado", bd("200")),
                TransaccionMotor.clasificada("Farmacia", bd("30"), "  "),
                TransaccionMotor.clasificada("Colectivo", bd("20"), "transporte")));
        assertEquals(bd("230"), resumen.get("sin_clasificar"));
        assertEquals(bd("20"), resumen.get("transporte"));
    }

    @Test
    void otras_se_conserva_como_clave_distinta() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Varios", bd("70"), "Otras")));
        assertEquals(bd("70"), resumen.get("otras"));
    }

    @Test
    void otros_no_se_fusiona_con_otras() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Varios", bd("70"), "otros"),
                TransaccionMotor.clasificada("Otros gastos", bd("30"), "Otras")));
        assertEquals(bd("70"), resumen.get("otros"));
        assertEquals(bd("30"), resumen.get("otras"));
    }

    @Test
    void el_resultado_es_inmodificable() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Mercado", bd("100"), "alimentacion")));
        assertThrows(UnsupportedOperationException.class, () -> resumen.put("ocio", bd("1")));
        assertThrows(UnsupportedOperationException.class, resumen::clear);
    }

    @Test
    void las_categorias_con_espacios_conservan_los_espacios_simples() {
        Map<String, BigDecimal> resumen = calculator.resumir(List.of(
                TransaccionMotor.clasificada("Tarjeta", bd("90"), "Deudas  y obligaciones financieras")));
        assertEquals(bd("90"), resumen.get("deudas y obligaciones financieras"));
    }
}
