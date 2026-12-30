package com.financeai.motor;

/** Frecuencia de ahorro declarada. La etiqueta es el formato externo del contrato v1.1. */
public enum FrecuenciaAhorro {
    ALTA("Alta"),
    MEDIA("Media"),
    BAJA("Baja");

    private final String etiquetaExterna;

    FrecuenciaAhorro(String etiquetaExterna) {
        this.etiquetaExterna = etiquetaExterna;
    }

    public String etiquetaExterna() {
        return etiquetaExterna;
    }

    /** Nivel RN-003: Alta y Media son verde; Baja es amarillo. */
    public Nivel nivelIndicador() {
        return this == BAJA ? Nivel.AMARILLO : Nivel.VERDE;
    }

    /** Acepta el formato externo y variantes previas, sin distinción de caso ni tildes. */
    public static FrecuenciaAhorro desdeTexto(String texto) {
        String normalizado = NormalizadorCategorias.normalizarTexto(texto);
        switch (normalizado) {
            case "alta":
                return ALTA;
            case "media":
                return MEDIA;
            case "baja":
                return BAJA;
            default:
                throw new IllegalArgumentException("Frecuencia de ahorro inválida: " + texto);
        }
    }
}
