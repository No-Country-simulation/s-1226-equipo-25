package com.financeai.motor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Formato de las variables de las plantillas MOT/REC: porcentajes enteros
 * (redondeo half-up) e importes con separador de miles {@code .} sin decimales.
 */
final class FormatoValores {

    private static final BigDecimal DIEZ_POR_CIENTO = new BigDecimal("0.10");
    private static final BigDecimal MIL = new BigDecimal("1000");

    private FormatoValores() {
    }

    /** Porcentaje entero, p. ej. {@code 35} para 35,4 y {@code 36} para 35,5. */
    static String porcentajeEntero(BigDecimal porcentaje) {
        return porcentaje.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    /** Importe entero agrupado con {@code .}, p. ej. {@code 1.234.567}. */
    static String monto(BigDecimal valor) {
        String entero = valor.setScale(0, RoundingMode.HALF_UP).toPlainString();
        boolean negativo = entero.startsWith("-");
        String digitos = negativo ? entero.substring(1) : entero;
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < digitos.length(); i++) {
            if (i > 0 && (digitos.length() - i) % 3 == 0) {
                resultado.append('.');
            }
            resultado.append(digitos.charAt(i));
        }
        return (negativo ? "-" : "") + resultado;
    }

    /** Importe con símbolo monetario, para la variable {@code {exceso}}. */
    static String montoConSimbolo(BigDecimal valor) {
        return "$" + monto(valor);
    }

    /**
     * 10% del importe de la categoría, redondeado al millar más cercano. Si el
     * importe de la categoría es cero, el resultado es cero.
     */
    static BigDecimal ahorroSugerido(BigDecimal montoCategoria) {
        if (montoCategoria.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal diezPorCiento = montoCategoria.multiply(DIEZ_POR_CIENTO);
        return diezPorCiento.divide(MIL, 0, RoundingMode.HALF_UP).multiply(MIL);
    }
}
