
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


public class ProgresoAnalisisResponseTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaProgresoAnalisisValido() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("COMPLETADO");
        progresoAnalisis.setEtapa("CLASIFICACION");
        progresoAnalisis.setMensaje("Gastos clasificados");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaEtapaVacia() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("COMPLETADO");
        progresoAnalisis.setEtapa("");
        progresoAnalisis.setMensaje("Gastos clasificados");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaEtapaPatternInvalido() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("COMPLETADO");
        progresoAnalisis.setEtapa("Probando");
        progresoAnalisis.setMensaje("Gastos clasificados");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaEstadoVacio() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("");
        progresoAnalisis.setEtapa("CLASIFICACION");
        progresoAnalisis.setMensaje("Gastos clasificados");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaEstadoPatternInvalido() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("Probando");
        progresoAnalisis.setEtapa("CLASIFICACION");
        progresoAnalisis.setMensaje("Gastos clasificados");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertFalse(violations.isEmpty());
    }
    
    @Test
    void rechazaMensajeVacio() {
        ProgresoAnalisisResponse progresoAnalisis = new ProgresoAnalisisResponse();
        progresoAnalisis.setEstado("COMPLETADO");
        progresoAnalisis.setEtapa("CLASIFICACION");
        progresoAnalisis.setMensaje("");
        
        Set<ConstraintViolation<ProgresoAnalisisResponse>> violations =
            validator.validate(progresoAnalisis);

        assertFalse(violations.isEmpty());
    }
}
