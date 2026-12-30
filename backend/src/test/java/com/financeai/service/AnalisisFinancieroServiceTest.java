package com.financeai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.Transaccion;
import com.financeai.motor.MotorAnalisisFinanciero;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnalisisFinancieroServiceTest {

    private final AnalisisFinancieroService service =
            new AnalisisFinancieroService(new MotorAnalisisFinanciero());

    private static Transaccion tx(String descripcion, double valor, String categoria) {
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion(descripcion);
        transaccion.setValor(valor);
        transaccion.setCategoria(categoria);
        return transaccion;
    }

    private static AnalisisFinancieroRequest request(
            double ingreso, double nivelEndeudamiento, String frecuencia, Transaccion... transacciones) {
        AnalisisFinancieroRequest request = new AnalisisFinancieroRequest();
        request.setIngreso_mensual(ingreso);
        request.setNivel_endeudamiento(nivelEndeudamiento);
        request.setFrecuencia_ahorro(frecuencia);
        request.setTransacciones(new ArrayList<>(List.of(transacciones)));
        return request;
    }

    @Test
    void saludableSinCategorias_devuelveContratoV11Completo() {
        AnalisisFinancieroResponse response = service.analizar(request(
                2000, 10, "Alta", tx("Mercado", 800, null)));

        assertEquals("Saludable", response.getPerfil_financiero());
        assertEquals("Estás Saludable: gastas el 40% de tu ingreso y tus deudas son bajas.",
                response.getMotivo());
        assertNull(response.getProbabilidad());
        assertEquals(1, response.getResumen_gastos().size());
        assertEquals(Double.valueOf(800.0), response.getResumen_gastos().get("sin_clasificar"));
        assertEquals("Alta", response.getIndicadores().getFrecuencia_ahorro());
        assertEquals(Double.valueOf(800.0), response.getIndicadores().getTotal_gastos());
        assertEquals(List.of("Mantén tu ritmo de ahorro. Si aún no tienes un fondo de emergencia, "
                + "apunta a cubrir 3 meses de gastos."), response.getRecomendaciones());
    }

    @Test
    void enRiesgoConCategoriaOcio_usaLaCategoriaRecibida() {
        AnalisisFinancieroResponse response = service.analizar(request(
                1000, 40, "Media",
                tx("Cine", 150, "ocio"),
                tx("Mercado", 350, null)));

        assertEquals("En riesgo", response.getPerfil_financiero());
        assertEquals("Estás En riesgo porque el 40% de tu ingreso va a pagar deudas.",
                response.getMotivo());
        assertEquals(Double.valueOf(150.0), response.getResumen_gastos().get("ocio"));
        assertEquals(Double.valueOf(350.0), response.getResumen_gastos().get("sin_clasificar"));
        assertEquals(2, response.getRecomendaciones().size());
        assertTrue(response.getRecomendaciones().get(0).startsWith("Empieza por tus deudas:"));
    }

    @Test
    void endeudamientoDecimal_noSeTrunca() {
        AnalisisFinancieroResponse response = service.analizar(request(
                1000, 35.4, "Alta", tx("Mercado", 500, null)));

        assertEquals(Double.valueOf(35.4), response.getIndicadores().getNivel_endeudamiento());
        // 35,4% es rojo (no amarillo como daría truncar a 35): el perfil es En riesgo.
        assertEquals("En riesgo", response.getPerfil_financiero());
        assertEquals("Estás En riesgo porque el 35% de tu ingreso va a pagar deudas.",
                response.getMotivo());
    }

    @Test
    void frecuenciaDeEntradaSeNormalizaEnLaSalida() {
        AnalisisFinancieroResponse media = service.analizar(request(
                1000, 10, "Media", tx("Mercado", 500, null)));
        assertEquals("Media", media.getIndicadores().getFrecuencia_ahorro());

        AnalisisFinancieroResponse alta = service.analizar(request(
                1000, 10, "ALTA", tx("Mercado", 500, null)));
        assertEquals("Alta", alta.getIndicadores().getFrecuencia_ahorro());
    }

    @Test
    void categoriaNulaVaciaOEspacios_terminaEnSinClasificar() {
        AnalisisFinancieroResponse response = service.analizar(request(
                2000, 10, "Alta",
                tx("Mercado", 100, null),
                tx("Verduleria", 200, ""),
                tx("Carniceria", 300, "   ")));

        assertEquals(1, response.getResumen_gastos().size());
        assertEquals(Double.valueOf(600.0), response.getResumen_gastos().get("sin_clasificar"));
    }

    @Test
    void resumenPreservaElOrdenDeAparicion() {
        AnalisisFinancieroResponse response = service.analizar(request(
                1000, 10, "Alta",
                tx("Colectivo", 100, "transporte"),
                tx("Cine", 150, "ocio"),
                tx("Mercado", 250, null)));

        assertEquals(List.of("transporte", "ocio", "sin_clasificar"),
                new ArrayList<>(response.getResumen_gastos().keySet()));
    }

    @Test
    void recomendaciones_no_superan_el_maximo_de_tres() {
        AnalisisFinancieroResponse response = service.analizar(request(
                1000, 50, "Alta",
                tx("Cine", 150, "ocio"),
                tx("Netflix", 50, null),
                tx("Spotify", 50, null),
                tx("Mercado", 950, null)));

        assertEquals(3, response.getRecomendaciones().size());
        assertTrue(response.getRecomendaciones().get(0).startsWith("Empieza por tus deudas:"));
        assertTrue(response.getRecomendaciones().get(1).startsWith("Este mes gastas $200"));
    }
}
