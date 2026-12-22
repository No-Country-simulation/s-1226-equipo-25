
package com.financeai.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class IndicadoresTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaIndicadorValido() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualVacio() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(null);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualCero() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(0);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualNegativo() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(-100);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaTotalGastoslVacio() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(null);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void aceptaTotalGastosPositivos() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(0.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaTotalGastoslNegativo() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(70.0);
        indicador.setTotal_gastos(-120.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoVacio() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(null);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoNegativo() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(-120.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoMayorA100() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("ALTA");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(101.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaFrecuenciaDeAhorroVacia() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(50.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaFrecuenciaDeAhorroSinPattern() {
        Indicadores indicador = new Indicadores();
        indicador.setFrecuencia_ahorro("Probando");
        indicador.setIngreso_mensual(400000);
        indicador.setNivel_endeudamiento(50.0);
        indicador.setTotal_gastos(140000.0);
        
        Set<ConstraintViolation<Indicadores>> violations =
                validator.validate(indicador);

        assertFalse(violations.isEmpty());
    }
}
