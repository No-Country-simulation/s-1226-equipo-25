
package com.financeai.service;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.dto.Indicadores;
import com.financeai.dto.Transaccion;
import com.financeai.motor.FrecuenciaAhorro;
import com.financeai.motor.MotorAnalisisFinanciero;
import com.financeai.motor.ResumenGastosCalculator;
import com.financeai.motor.TransaccionMotor;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AnalisisFinancieroService {

    private final MotorAnalisisFinanciero motor;

    public AnalisisFinancieroService(MotorAnalisisFinanciero motor) {
        this.motor = motor;
    }

    public AnalisisFinancieroResponse analizar(AnalisisFinancieroRequest request) {
        MotorAnalisisFinanciero.Entrada entrada = new MotorAnalisisFinanciero.Entrada(
                BigDecimal.valueOf(request.getIngreso_mensual()),
                BigDecimal.valueOf(request.getNivel_endeudamiento()),
                FrecuenciaAhorro.desdeTexto(request.getFrecuencia_ahorro()),
                request.getTransacciones().stream()
                        .map(this::aTransaccionMotor)
                        .toList());

        MotorAnalisisFinanciero.Resultado resultado = motor.analizar(entrada);

        Map<String, Double> resumenGastos = new LinkedHashMap<>();
        resultado.resumenGastos().forEach((categoria, monto) -> resumenGastos.put(categoria, monto.doubleValue()));

        Indicadores indicadores = new Indicadores();
        indicadores.setIngreso_mensual(entrada.ingresoMensual().doubleValue());
        indicadores.setTotal_gastos(resultado.totalGastos().doubleValue());
        indicadores.setNivel_endeudamiento(entrada.nivelEndeudamiento().doubleValue());
        indicadores.setFrecuencia_ahorro(entrada.frecuenciaAhorro().etiquetaExterna());

        AnalisisFinancieroResponse response = new AnalisisFinancieroResponse();
        response.setPerfil_financiero(resultado.perfil().etiquetaExterna());
        response.setProbabilidad(null);
        response.setMotivo(resultado.motivo());
        response.setResumen_gastos(resumenGastos);
        response.setIndicadores(indicadores);
        response.setRecomendaciones(resultado.recomendaciones());
        return response;
    }

    private TransaccionMotor aTransaccionMotor(Transaccion transaccion) {
        String categoria = transaccion.getCategoria();
        if (categoria == null || categoria.isBlank()) {
            categoria = ResumenGastosCalculator.SIN_CLASIFICAR;
        }
        return new TransaccionMotor(
                transaccion.getDescripcion(),
                BigDecimal.valueOf(transaccion.getValor()),
                categoria);
    }
}
