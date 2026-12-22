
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


public class ClasificacionTransaccionesRequestTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaClasificacionTransaccionesRequest(){
        ArrayList<Transaccion> transacciones = new ArrayList<>();
        
        Transaccion transaccion = new Transaccion();
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setValor(1500.0);
        
        transacciones.add(transaccion);
        
        ClasificacionTransaccionesRequest clasificacionTransaccionesRequest = new ClasificacionTransaccionesRequest();
        clasificacionTransaccionesRequest.setTransacciones(transacciones);
        
        Set<ConstraintViolation<ClasificacionTransaccionesRequest>> violations =
            validator.validate(clasificacionTransaccionesRequest);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaTransaccionesVacia(){        
        ClasificacionTransaccionesRequest clasificacionTransaccionesRequest = new ClasificacionTransaccionesRequest();
        clasificacionTransaccionesRequest.setTransacciones(null);
        
        Set<ConstraintViolation<ClasificacionTransaccionesRequest>> violations =
            validator.validate(clasificacionTransaccionesRequest);

        assertFalse(violations.isEmpty());
    }
}
