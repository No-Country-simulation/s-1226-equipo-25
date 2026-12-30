
package com.financeai.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

public class EnvConfigTest {
    @Test
    void getDevuelveValorDefaultCuandoVariableNoExiste() {
        String result = EnvConfig.get(
                "VARIABLE_QUE_NO_EXISTE",
                "valor por defecto"
        );

        assertEquals("valor por defecto", result);
    }
    
    @Test
    void getDevuelveNullCuandoVariableNoExisteYDefaultEsNull() {
        String result = EnvConfig.get(
                "VARIABLE_QUE_NO_EXISTE",
                null
        );

        assertNull(result);
    }
    
    @Test
    void getDevuelveValorDefaultVacioCuandoCorresponde() {
        String result = EnvConfig.get(
                "VARIABLE_QUE_NO_EXISTE",
                ""
        );

        assertEquals("", result);
    }
}
