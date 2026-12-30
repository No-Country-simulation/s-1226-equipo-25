package com.financeai.motor;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Selección de recomendaciones (RN-017): candidatas de catálogo ordenadas por
 * prioridad ascendente, con máximo de 3. REC-11 es fallback exclusivo cuando
 * ninguna otra recomendación aplica; con las reglas RN-003/RN-017 vigentes y
 * un {@link Contexto} válido ese fallback es defensivo y actualmente
 * inalcanzable, porque todo perfil no saludable genera alguna candidata de
 * indicador. REC_10C no se activa en esta implementación.
 */
public class RecomendacionesCalculator {

    public static final int MAX_RECOMENDACIONES = 3;

    /** Alias de suscripción confirmados para V1. Ampliar solo con alias confirmados. */
    private static final List<String> ALIAS_SUSCRIPCIONES = List.of("netflix", "spotify");

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal NOVENTA = new BigDecimal("90");

    /** Datos ya evaluados que las reglas de recomendación necesitan. */
    public record Contexto(
            PerfilFinanciero perfil,
            Nivel nivelDeuda,
            Nivel nivelGastos,
            FrecuenciaAhorro frecuenciaAhorro,
            BigDecimal ingresoMensual,
            BigDecimal porcentajeDeuda,
            BigDecimal porcentajeGasto,
            BigDecimal totalGastos,
            Map<String, BigDecimal> resumenGastos,
            List<TransaccionMotor> transacciones) {

        public Contexto {
            Objects.requireNonNull(perfil, "perfil es obligatorio");
            Objects.requireNonNull(nivelDeuda, "nivelDeuda es obligatorio");
            Objects.requireNonNull(nivelGastos, "nivelGastos es obligatorio");
            Objects.requireNonNull(frecuenciaAhorro, "frecuenciaAhorro es obligatoria");
            Objects.requireNonNull(ingresoMensual, "ingresoMensual es obligatorio");
            Objects.requireNonNull(porcentajeDeuda, "porcentajeDeuda es obligatorio");
            Objects.requireNonNull(porcentajeGasto, "porcentajeGasto es obligatorio");
            Objects.requireNonNull(totalGastos, "totalGastos es obligatorio");
            Objects.requireNonNull(resumenGastos, "resumenGastos es obligatorio");
            Objects.requireNonNull(transacciones, "transacciones es obligatoria");
            if (ingresoMensual.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El ingreso mensual debe ser mayor a cero");
            }
            if (porcentajeDeuda.compareTo(BigDecimal.ZERO) < 0
                    || porcentajeDeuda.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("El nivel de endeudamiento debe estar entre 0 y 100");
            }
            if (porcentajeGasto.compareTo(BigDecimal.ZERO) < 0 || totalGastos.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Los valores de gasto no pueden ser negativos");
            }
            BigDecimal porcentajeEsperado = totalGastos.multiply(new BigDecimal("100"))
                    .divide(ingresoMensual, MathContext.DECIMAL128);
            if (porcentajeGasto.compareTo(porcentajeEsperado) != 0) {
                throw new IllegalArgumentException(
                        "El porcentaje de gasto " + porcentajeGasto
                                + " no coincide con los importes; se esperaba " + porcentajeEsperado);
            }
            for (Map.Entry<String, BigDecimal> entrada : resumenGastos.entrySet()) {
                Objects.requireNonNull(entrada.getKey(), "las claves del resumen no pueden ser nulas");
                Objects.requireNonNull(entrada.getValue(), "los importes del resumen no pueden ser nulos");
                if (entrada.getValue().compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Los importes del resumen no pueden ser negativos");
                }
            }
            resumenGastos = Collections.unmodifiableMap(new LinkedHashMap<>(resumenGastos));
            transacciones = List.copyOf(transacciones);

            Nivel gastosEsperado = PerfilCalculator.clasificarGastosPorImporte(totalGastos, ingresoMensual);
            if (gastosEsperado != nivelGastos) {
                throw new IllegalArgumentException(
                        "El nivel de gastos " + nivelGastos + " no coincide con los importes; se esperaba "
                                + gastosEsperado);
            }
            PerfilFinanciero perfilEsperado = PerfilCalculator.determinarPerfil(
                    nivelDeuda, nivelGastos, frecuenciaAhorro.nivelIndicador());
            if (perfilEsperado != perfil) {
                throw new IllegalArgumentException(
                        "El perfil " + perfil + " no coincide con los indicadores; se esperaba " + perfilEsperado);
            }
            BigDecimal sumaResumen = resumenGastos.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sumaResumen.compareTo(totalGastos) != 0) {
                throw new IllegalArgumentException("El resumen de gastos no suma el total de gastos");
            }
        }
    }

    /** Recomendación seleccionada, con su código de catálogo ya interpolado. */
    public record Candidata(CatalogoRecomendaciones codigo, int prioridad, String texto) {
    }

    public List<Candidata> generar(Contexto contexto) {
        Objects.requireNonNull(contexto, "contexto es obligatorio");
        List<Candidata> candidatas = new ArrayList<>();

        if (contexto.nivelDeuda() == Nivel.ROJO) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_01, contexto,
                    Map.of("{pct_deuda}", FormatoValores.porcentajeEntero(contexto.porcentajeDeuda()))));
        }
        if (contexto.totalGastos().compareTo(contexto.ingresoMensual()) > 0) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_02, contexto,
                    Map.of("{exceso}", FormatoValores.montoConSimbolo(
                            contexto.totalGastos().subtract(contexto.ingresoMensual())))));
        }
        boolean gastosEntre90Y100 =
                contexto.totalGastos().multiply(CIEN)
                                .compareTo(contexto.ingresoMensual().multiply(NOVENTA)) > 0
                        && contexto.totalGastos().compareTo(contexto.ingresoMensual()) <= 0;
        if (gastosEntre90Y100) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_03, contexto,
                    Map.of("{pct_gasto}", FormatoValores.porcentajeEntero(contexto.porcentajeGasto()))));
        }
        if (contexto.nivelDeuda() == Nivel.AMARILLO && contexto.perfil() != PerfilFinanciero.SALUDABLE) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_04, contexto,
                    Map.of("{pct_deuda}", FormatoValores.porcentajeEntero(contexto.porcentajeDeuda()))));
        }
        if (contexto.nivelGastos() == Nivel.AMARILLO && contexto.perfil() != PerfilFinanciero.SALUDABLE) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_05, contexto,
                    Map.of("{pct_gasto}", FormatoValores.porcentajeEntero(contexto.porcentajeGasto()))));
        }

        agregarCategoriaPrincipalNoEsencial(candidatas, contexto);

        if (contexto.frecuenciaAhorro() == FrecuenciaAhorro.BAJA
                && contexto.perfil() != PerfilFinanciero.SALUDABLE) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_08, contexto, Map.of()));
        }

        agregarSuscripciones(candidatas, contexto);

        if (contexto.perfil() == PerfilFinanciero.SALUDABLE) {
            if (contexto.frecuenciaAhorro() == FrecuenciaAhorro.ALTA) {
                candidatas.add(candidata(CatalogoRecomendaciones.REC_10A, contexto, Map.of()));
            } else if (contexto.frecuenciaAhorro() == FrecuenciaAhorro.MEDIA) {
                candidatas.add(candidata(CatalogoRecomendaciones.REC_10B, contexto, Map.of()));
            }
            // REC_10C: sin activación en esta implementación (ver catálogo).
        }

        // Fallback defensivo: con un Contexto válido y las reglas vigentes todo
        // perfil no saludable ya generó alguna candidata de indicador, así que
        // en la práctica esta rama es inalcanzable. Se mantiene por contrato.
        if (candidatas.isEmpty() && contexto.perfil() != PerfilFinanciero.SALUDABLE) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_11, contexto, Map.of()));
        }

        candidatas.sort(Comparator.comparingInt(Candidata::prioridad)
                .thenComparing(candidata -> candidata.codigo().ordinal()));
        return candidatas.stream().limit(MAX_RECOMENDACIONES).toList();
    }

    /**
     * REC-06/REC-07: entre {@code ocio} y {@code otras}, solo la categoría de
     * mayor importe que alcance el 10% inclusivo del ingreso. Empate exacto:
     * Ocio.
     */
    private void agregarCategoriaPrincipalNoEsencial(List<Candidata> candidatas, Contexto contexto) {
        BigDecimal ocio = contexto.resumenGastos().getOrDefault("ocio", BigDecimal.ZERO);
        BigDecimal otras = contexto.resumenGastos().getOrDefault("otras", BigDecimal.ZERO);
        boolean ocioCalifica = alcanzaUmbral(ocio, contexto.ingresoMensual());
        boolean otrasCalifica = alcanzaUmbral(otras, contexto.ingresoMensual());
        if (!ocioCalifica && !otrasCalifica) {
            return;
        }
        boolean ganaOcio = ocioCalifica && (!otrasCalifica || ocio.compareTo(otras) >= 0);
        if (ganaOcio) {
            BigDecimal porcentajeCategoria = ocio.multiply(CIEN)
                    .divide(contexto.ingresoMensual(), MathContext.DECIMAL64);
            candidatas.add(candidata(CatalogoRecomendaciones.REC_06, contexto, Map.of(
                    "{pct_cat_ingreso}", FormatoValores.porcentajeEntero(porcentajeCategoria),
                    "{ahorro_sugerido}", FormatoValores.monto(FormatoValores.ahorroSugerido(ocio)),
                    "{monto_cat}", FormatoValores.monto(ocio))));
        } else {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_07, contexto, Map.of(
                    "{monto_cat}", FormatoValores.monto(otras),
                    "{pct_cat_ingreso}", FormatoValores.porcentajeEntero(
                            otras.multiply(CIEN).divide(contexto.ingresoMensual(), MathContext.DECIMAL64)))));
        }
    }

    /** REC-09: cuenta servicios de suscripción distintos detectados por descripción. */
    private void agregarSuscripciones(List<Candidata> candidatas, Contexto contexto) {
        TreeSet<String> serviciosDistintos = new TreeSet<>();
        BigDecimal montoRecurrente = BigDecimal.ZERO;
        for (TransaccionMotor transaccion : contexto.transacciones()) {
            String descripcion = NormalizadorCategorias.normalizarTexto(transaccion.descripcion());
            boolean detectada = false;
            for (String alias : ALIAS_SUSCRIPCIONES) {
                if (descripcion.contains(alias)) {
                    serviciosDistintos.add(alias);
                    detectada = true;
                }
            }
            if (detectada) {
                montoRecurrente = montoRecurrente.add(transaccion.valor());
            }
        }
        if (serviciosDistintos.size() >= 2) {
            candidatas.add(candidata(CatalogoRecomendaciones.REC_09, contexto, Map.of(
                    "{n_suscripciones}", String.valueOf(serviciosDistintos.size()),
                    "{monto_recurrente}", FormatoValores.monto(montoRecurrente))));
        }
    }

    private boolean alcanzaUmbral(BigDecimal montoCategoria, BigDecimal ingresoMensual) {
        // monto >= 10% del ingreso, sin dividir (exacto en el borde inclusivo).
        return montoCategoria.compareTo(BigDecimal.ZERO) > 0
                && montoCategoria.multiply(CIEN).compareTo(ingresoMensual.multiply(BigDecimal.TEN)) >= 0;
    }

    private Candidata candidata(
            CatalogoRecomendaciones codigo, Contexto contexto, Map<String, String> variables) {
        String texto = codigo.plantillaPara(contexto.perfil());
        for (Map.Entry<String, String> variable : variables.entrySet()) {
            texto = texto.replace(variable.getKey(), variable.getValue());
        }
        return new Candidata(codigo, codigo.prioridad(), texto);
    }
}
