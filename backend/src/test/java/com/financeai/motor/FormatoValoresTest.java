package com.financeai.motor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FormatoValoresTest {

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static void assertMismoValor(String esperado, BigDecimal actual) {
        assertEquals(0, bd(esperado).compareTo(actual));
    }

    @Test
    void porcentaje_entero_redondea_half_up() {
        assertEquals("35", FormatoValores.porcentajeEntero(bd("35.4")));
        assertEquals("36", FormatoValores.porcentajeEntero(bd("35.5")));
        assertEquals("0", FormatoValores.porcentajeEntero(bd("0.4")));
        assertEquals("1", FormatoValores.porcentajeEntero(bd("0.5")));
        assertEquals("100", FormatoValores.porcentajeEntero(bd("99.5")));
    }

    @Test
    void monto_agrupa_de_a_miles_con_punto() {
        assertEquals("0", FormatoValores.monto(bd("0")));
        assertEquals("999", FormatoValores.monto(bd("999")));
        assertEquals("1.000", FormatoValores.monto(bd("1000")));
        assertEquals("1.234.567", FormatoValores.monto(bd("1234567")));
        assertEquals("130", FormatoValores.monto(bd("129.5")));
    }

    @Test
    void monto_con_simbolo_agrega_dolar() {
        assertEquals("$1.150", FormatoValores.montoConSimbolo(bd("1150")));
        assertEquals("$150", FormatoValores.montoConSimbolo(bd("150")));
    }

    @Test
    void ahorro_sugerido_redondea_al_millar_mas_cercano() {
        assertMismoValor("2000", FormatoValores.ahorroSugerido(bd("20000"))); // 10% = 2000
        assertMismoValor("2000", FormatoValores.ahorroSugerido(bd("15000"))); // 10% = 1500 -> 2000
        assertMismoValor("1000", FormatoValores.ahorroSugerido(bd("14999"))); // 10% = 1499.9 -> 1000
    }

    @Test
    void ahorro_sugerido_menor_a_un_mil_redondea_sin_minimo() {
        assertMismoValor("0", FormatoValores.ahorroSugerido(bd("100"))); // 10% = 10 -> 0 al millar más cercano
        assertMismoValor("1000", FormatoValores.ahorroSugerido(bd("9999"))); // 10% = 999.9 -> 1000
    }

    @Test
    void ahorro_sugerido_con_importe_cero_es_cero() {
        assertMismoValor("0", FormatoValores.ahorroSugerido(bd("0")));
    }
}
