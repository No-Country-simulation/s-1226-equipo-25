
package com.financeai.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class AnalisisFinancieroRequestTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaIndicadorValido() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(40.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualVacio() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(null);
        analisisFinancieroRequest.setNivel_endeudamiento(40.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualCero() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(0);
        analisisFinancieroRequest.setNivel_endeudamiento(40.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaIngresoMensualNegativo() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(-120);
        analisisFinancieroRequest.setNivel_endeudamiento(40.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoVacio() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(null);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoNegativo() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(-120.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaNivelEndeudamientoMayorA100() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("ALTA");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(120.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaFrecuenciaDeAhorroVacia() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(50.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaFrecuenciaDeAhorroSinPattern() {
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        transacciones.add(transaccion);
        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("Probando");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(50.0);
        analisisFinancieroRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaTransaccionesVacia() {        
        AnalisisFinancieroRequest analisisFinancieroRequest = new AnalisisFinancieroRequest();
        analisisFinancieroRequest.setFrecuencia_ahorro("Probando");
        analisisFinancieroRequest.setIngreso_mensual(740000);
        analisisFinancieroRequest.setNivel_endeudamiento(50.0);
        analisisFinancieroRequest.setTransacciones(null);
        
        Set<ConstraintViolation<AnalisisFinancieroRequest>> violations =
                validator.validate(analisisFinancieroRequest);

        assertFalse(violations.isEmpty());
    }
}
