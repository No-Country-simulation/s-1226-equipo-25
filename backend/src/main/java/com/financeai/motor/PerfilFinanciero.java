package com.financeai.motor;

/** Perfil financiero según RN-003. La etiqueta es el formato externo del contrato v1.1. */
public enum PerfilFinanciero {
    SALUDABLE("Saludable"),
    EN_OBSERVACION("En observación"),
    EN_RIESGO("En riesgo");

    private final String etiquetaExterna;

    PerfilFinanciero(String etiquetaExterna) {
        this.etiquetaExterna = etiquetaExterna;
    }

    public String etiquetaExterna() {
        return etiquetaExterna;
    }
}
