package com.financeai.motor;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Normalización RN-001 de textos y categorías: minúsculas, sin tildes,
 * espacios colapsados. Categorías: {@code entretenimiento} se mapea a {@code ocio}.
 * No clasifica transacciones: solo normaliza valores ya recibidos.
 */
public final class NormalizadorCategorias {

    private NormalizadorCategorias() {
    }

    /** Normaliza un texto libre (descripción o categoría cruda). */
    public static String normalizarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String descompuesto = Normalizer.normalize(texto, Normalizer.Form.NFD);
        String sinTildes = descompuesto.replaceAll("\\p{M}+", "");
        return sinTildes.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    /**
     * Normaliza una categoría recibida. Devuelve {@code null} si la entrada es
     * nula o está en blanco (transacción sin clasificar).
     */
    public static String normalizarCategoria(String categoria) {
        String normalizada = normalizarTexto(categoria);
        if (normalizada.isEmpty()) {
            return null;
        }
        return "entretenimiento".equals(normalizada) ? "ocio" : normalizada;
    }
}
