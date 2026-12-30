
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


public class ClasificacionTransaccionesResponseTest {
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }
    
    @Test
    void aceptaClasificacionTransaccionesResponseValido(){
        ClasificacionTransaccionesResponse response = new ClasificacionTransaccionesResponse();
        
        
        TransaccionClasificada transaccion = new TransaccionClasificada();
        transaccion.setCategoria("Alimentacion");
        transaccion.setValor(1500.0);
        transaccion.setDescripcion("Compras supermercado");
        transaccion.setConfianza(0.75);
        transaccion.setNivel_confianza("MEDIA");
        
        ArrayList<TransaccionClasificada> transacciones = new ArrayList<>();
        transacciones.add(transaccion);
        
        response.setTransacciones(transacciones);
        
        Set<ConstraintViolation<ClasificacionTransaccionesResponse>> violations =
            validator.validate(response);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void rechazaTransaccionesClasificadasVacia(){
        ClasificacionTransaccionesResponse response = new ClasificacionTransaccionesResponse();
        
        response.setTransacciones(new ArrayList<>());
        
        Set<ConstraintViolation<ClasificacionTransaccionesResponse>> violations =
            validator.validate(response);

        assertFalse(violations.isEmpty());
    }
}
