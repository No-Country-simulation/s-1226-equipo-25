package com.financeai.motor;

/**
 * Catálogo REC (RN-017). Textos literales por variante de perfil, sin
 * paráfrasis. Una variante nula indica que la recomendación no aplica a ese
 * perfil. REC_10C se conserva en el catálogo pero no se activa en esta
 * implementación (sin condición inequívoca compatible con RN-003).
 */
public enum CatalogoRecomendaciones {
    REC_01(1, null, null,
            "Empieza por tus deudas: hoy usan el {pct_deuda}% de tu ingreso. "
                    + "Pagar primero la de mayor interés te da aire más rápido."),
    REC_02(2, null, null,
            "Este mes gastas {exceso} más de lo que ingresa. "
                    + "Elige 1 o 2 gastos no esenciales para pausar hasta equilibrar."),
    REC_03(3, null, null,
            "Tus gastos usan el {pct_gasto}% de tu ingreso y casi no queda margen. "
                    + "Ponte un tope semanal para lo no esencial."),
    REC_04(4, null,
            "El {pct_deuda}% de tu ingreso va a deudas. "
                    + "Evita sumar cuotas nuevas este mes para que ese número baje.",
            "El {pct_deuda}% de tu ingreso va a deudas. "
                    + "Antes de sumar otra cuota, termina de pagar alguna de las actuales."),
    REC_05(5, null,
            "Tus gastos usan el {pct_gasto}% de tu ingreso. "
                    + "Intenta bajar a 70% para que te quede más margen a fin de mes.",
            "Tus gastos usan el {pct_gasto}% de tu ingreso. "
                    + "Revisa tus 3 gastos más grandes y elige uno que puedas ajustar."),
    REC_06(6,
            "Ocio es el {pct_cat_ingreso}% de tu ingreso. Está bien disfrutar; "
                    + "si quieres ahorrar más, ese es tu margen.",
            "Reduce Ocio un 10% y liberas unos {ahorro_sugerido} al mes para ahorro o deudas.",
            "Pausa por un mes parte de tu gasto en Ocio ({monto_cat}). "
                    + "Es lo más fácil de ajustar sin tocar lo esencial."),
    REC_07(7,
            "Tienes {monto_cat} en Otras. Revisa qué hay ahí: "
                    + "conocer tus gastos te ayuda a mantener el rumbo.",
            "{monto_cat} quedaron en Otras. Revisa esos gastos: "
                    + "suelen esconder compras chicas que suman.",
            "Revisa los {monto_cat} en Otras. "
                    + "Saber en qué se van te ayuda a decidir qué pausar primero."),
    REC_08(8, null,
            "Separa un monto fijo apenas cobras, aunque sea chico. "
                    + "Ahorrar seguido pesa más que ahorrar mucho.",
            "Cuando puedas, aparta aunque sea un poco al cobrar. "
                    + "Un pequeño colchón te protege de imprevistos."),
    REC_09(9,
            "Tienes {n_suscripciones} suscripciones por {monto_recurrente} al mes. "
                    + "Revisa si todas siguen valiendo la pena.",
            "Pagas {monto_recurrente} al mes en suscripciones. "
                    + "Cancela las que no usaste en el último mes.",
            "Pausa las suscripciones que no sean imprescindibles: "
                    + "hoy suman {monto_recurrente} al mes."),
    REC_10A(10,
            "Mantén tu ritmo de ahorro. Si aún no tienes un fondo de emergencia, "
                    + "apunta a cubrir 3 meses de gastos.",
            null, null),
    REC_10B(10,
            "Ya ahorras seguido. Prueba automatizar el ahorro el mismo día que cobras.",
            null, null),
    REC_10C(11,
            "Tus números están en orden. Revisa tus gastos una vez al mes para seguir así.",
            null, null),
    REC_11(11, null,
            "Anota tus gastos durante un mes. "
                    + "Ver en qué se va tu dinero es el primer paso para ordenarlo.",
            "Anota tus gastos durante un mes. "
                    + "Ver en qué se va tu dinero es el primer paso para ordenarlo.");

    private final int prioridad;
    private final String textoSaludable;
    private final String textoObservacion;
    private final String textoRiesgo;

    CatalogoRecomendaciones(int prioridad, String textoSaludable, String textoObservacion, String textoRiesgo) {
        this.prioridad = prioridad;
        this.textoSaludable = textoSaludable;
        this.textoObservacion = textoObservacion;
        this.textoRiesgo = textoRiesgo;
    }

    public int prioridad() {
        return prioridad;
    }

    /** Plantilla literal de la variante del perfil indicado. */
    public String plantillaPara(PerfilFinanciero perfil) {
        String plantilla = switch (perfil) {
            case SALUDABLE -> textoSaludable;
            case EN_OBSERVACION -> textoObservacion;
            case EN_RIESGO -> textoRiesgo;
        };
        if (plantilla == null) {
            throw new IllegalStateException(name() + " no aplica al perfil " + perfil);
        }
        return plantilla;
    }
}
