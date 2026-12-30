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


public class TransaccionTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaTransaccionesValidas() {

        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compra supermercado");
        transaccion.setValor(1500.0);

        Set<ConstraintViolation<Transaccion>> violations =
                validator.validate(transaccion);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaDescripcionesVacias() {
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("");
        transaccion.setValor(1500.0);
        
        Set<ConstraintViolation<Transaccion>> violations = 
                validator.validate(transaccion);
        
        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaValorCero() {
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compra supermercado");
        transaccion.setValor(0.0);
        
        Set<ConstraintViolation<Transaccion>> violations = 
                validator.validate(transaccion);
        
        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaValorNegativo() {
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compra supermercado");
        transaccion.setValor(-1.0);
        
        Set<ConstraintViolation<Transaccion>> violations = 
                validator.validate(transaccion);
        
        assertFalse(violations.isEmpty());
    }
}
