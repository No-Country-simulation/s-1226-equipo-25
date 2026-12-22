
package com.financeai.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AnalisisFinancieroResponseTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaAnalisisFinancieroResponseValido() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(0.6);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaPerfilFinancieroSinPattern() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("Probando");
        analisisFinancieroResponse.setProbabilidad(0.6);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaProbabilidadVacia() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(null);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaProbabilidadMenorA0() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(-2.0);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaProbabilidadMayorA1() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(1.5);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaResumenGastosVacio() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(0.5);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaIndicadoresVacio() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add(0, "Buen nivel de ahorro");
        recomendaciones.add(1, "Hay que mejorar en los gastos hormiga");
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(null);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(0.5);
        analisisFinancieroResponse.setRecomendaciones(recomendaciones);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaRecomendacionesVacio() {
        Map<String,Double> resumen_gastos = new HashMap<>();
        resumen_gastos.put("Alimentacion", 1200.0);
        resumen_gastos.put("Transporte", 200.0);
        resumen_gastos.put("Entretenimiento", 400.0);
        
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        
        AnalisisFinancieroResponse analisisFinancieroResponse = new AnalisisFinancieroResponse();
        analisisFinancieroResponse.setIndicadores(indicador);
        analisisFinancieroResponse.setPerfil_financiero("SALUDABLE");
        analisisFinancieroResponse.setProbabilidad(0.5);
        analisisFinancieroResponse.setRecomendaciones(null);
        analisisFinancieroResponse.setResumen_gastos(resumen_gastos);
        
        Set<ConstraintViolation<AnalisisFinancieroResponse>> violations =
            validator.validate(analisisFinancieroResponse);

        assertFalse(violations.isEmpty());
    }
}
