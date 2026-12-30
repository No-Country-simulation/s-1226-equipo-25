package com.financeai.motor;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Transacción de entrada del motor. {@code categoria} es la categoría ya
 * clasificada por la capa correspondiente y puede ser nula (sin clasificar);
 * el motor no clasifica descripciones.
 */
public record TransaccionMotor(String descripcion, BigDecimal valor, String categoria) {

    public TransaccionMotor {
        Objects.requireNonNull(descripcion, "descripcion es obligatoria");
        if (descripcion.isBlank()) {
            throw new IllegalArgumentException("descripcion no puede estar vacía");
        }
        Objects.requireNonNull(valor, "valor es obligatorio");
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("valor debe ser mayor a cero");
        }
    }

    /** Atajo para una transacción sin categoría clasificada. */
    public static TransaccionMotor sinClasificar(String descripcion, BigDecimal valor) {
        return new TransaccionMotor(descripcion, valor, null);
    }

    /** Atajo para una transacción ya clasificada (sintética o proveniente de E2-11). */
    public static TransaccionMotor clasificada(String descripcion, BigDecimal valor, String categoria) {
        return new TransaccionMotor(descripcion, valor, categoria);
    }
}
