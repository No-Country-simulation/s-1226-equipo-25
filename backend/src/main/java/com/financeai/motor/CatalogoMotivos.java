package com.financeai.motor;

/** Catálogo MOT (RN-018). Textos literales, sin paráfrasis. */
public enum CatalogoMotivos {
    MOT_01("Estás En riesgo porque el {pct_deuda}% de tu ingreso va a pagar deudas."),
    MOT_02("Estás En riesgo porque este mes tus gastos superan tu ingreso en {exceso}."),
    MOT_03("Estás En riesgo porque tus gastos ocupan el {pct_gasto}% de tu ingreso."),
    MOT_04("Estás En riesgo porque tus gastos, tus deudas y tu ahorro están en zona de alerta."),
    MOT_05("Estás En observación porque el {pct_deuda}% de tu ingreso va a pagar deudas."),
    MOT_06("Estás En observación porque tus gastos ocupan el {pct_gasto}% de tu ingreso."),
    MOT_07("Estás En observación porque ahorras con poca frecuencia."),
    MOT_08("Estás Saludable: gastas el {pct_gasto}% de tu ingreso y tus deudas son bajas.");

    private final String plantilla;

    CatalogoMotivos(String plantilla) {
        this.plantilla = plantilla;
    }

    public String plantilla() {
        return plantilla;
    }
}
