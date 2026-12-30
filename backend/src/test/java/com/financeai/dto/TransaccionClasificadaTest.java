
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

public class TransaccionClasificadaTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaTransaccionClasificadaValido() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("Compras supermercado");
        transaccionClasificada.setValor(3400.0);
        transaccionClasificada.setCategoria("Alimentacion");
        transaccionClasificada.setConfianza(0.75);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaDescripcionVacia() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("");
        transaccionClasificada.setValor(3400.0);
        transaccionClasificada.setCategoria("Alimentacion");
        transaccionClasificada.setConfianza(0.75);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaValorNegativo() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("Compras supermercado");
        transaccionClasificada.setValor(-100.0);
        transaccionClasificada.setCategoria("Alimentacion");
        transaccionClasificada.setConfianza(0.75);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaValorIgualA0() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("Compras supermercado");
        transaccionClasificada.setValor(0.0);
        transaccionClasificada.setCategoria("Alimentacion");
        transaccionClasificada.setConfianza(0.75);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaCategoriaVacio() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("Compras supermercado");
        transaccionClasificada.setValor(1500.0);
        transaccionClasificada.setCategoria("");
        transaccionClasificada.setConfianza(0.75);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaConfianzaVacia() {
        TransaccionClasificada transaccionClasificada = new TransaccionClasificada();
        transaccionClasificada.setDescripcion("Compras supermercado");
        transaccionClasificada.setValor(1500.0);
        transaccionClasificada.setCategoria("Alimentacion");
        transaccionClasificada.setConfianza(null);
        transaccionClasificada.setNivel_confianza("MEDIA");
        
        Set<ConstraintViolation<TransaccionClasificada>> violations =
            validator.validate(transaccionClasificada);

        assertFalse(violations.isEmpty());
    }
}
