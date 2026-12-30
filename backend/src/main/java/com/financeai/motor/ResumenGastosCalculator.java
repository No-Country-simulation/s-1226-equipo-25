package com.financeai.motor;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Agrega los importes por categoría normalizada (RN-001). */
public class ResumenGastosCalculator {

    public static final String SIN_CLASIFICAR = "sin_clasificar";

    /** Las transacciones sin categoría se acumulan bajo {@link #SIN_CLASIFICAR}. El resultado es inmodificable. */
    public Map<String, BigDecimal> resumir(List<TransaccionMotor> transacciones) {
        Objects.requireNonNull(transacciones, "transacciones es obligatoria");
        Map<String, BigDecimal> resumen = new LinkedHashMap<>();
        for (TransaccionMotor transaccion : transacciones) {
            String categoria = NormalizadorCategorias.normalizarCategoria(transaccion.categoria());
            String clave = categoria != null ? categoria : SIN_CLASIFICAR;
            resumen.merge(clave, transaccion.valor(), BigDecimal::add);
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(resumen));
    }
}
