
package com.financeai.controller;

import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.service.ClasificacionTransaccionesService;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClasificacionTransaccionesController.class)
public class ClasificacionTransaccionesControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClasificacionTransaccionesService service;
    
     @Test
    void aceptaClasificacionTransaccionesValido() throws Exception {

        ClasificacionTransaccionesResponse response =
                new ClasificacionTransaccionesResponse();

        when(service.clasificar(any(ClasificacionTransaccionesRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/clasificacion-transacciones")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "transacciones": [
                        {
                          "descripcion": "Compras supermercado",
                          "valor": 1500.0,
                          "categoria": "Alimentacion"
                        },
                        {
                          "descripcion": "Pago de alquiler",
                          "valor": 12000.0,
                          "categoria": "Vivienda"
                        }
                      ]
                    }
                    """))
                .andExpect(status().isOk());

        verify(service).clasificar(any(ClasificacionTransaccionesRequest.class));
    }
    
    @Test
    void rechazaClasificacionTransaccionesInvalido() throws Exception {
        mockMvc.perform(post("/clasificacion-transacciones")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "transacciones": [
                        {
                          "descripcion": "Compras supermercado",
                          "valor": -1200.0,
                          "categoria": "Alimentacion"
                        },
                        {
                          "descripcion": "Pago de alquiler",
                          "valor": 12000.0,
                          "categoria": "Vivienda"
                        }
                      ]
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
    
    @Test
    void rechazaBodyVacio() throws Exception {
        mockMvc.perform(post("/clasificacion-transacciones")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
    
    @Test
    void rechazaBodyMalFormado() throws Exception {
        mockMvc.perform(post("/clasificacion-transacciones")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "transacciones": [
                        {
                          "descripcion": "Compras supermercado",
                          "valor": -1200.0,
                        },
                        {
                          "descripcion": "Pago de alquiler",
                          "valor": 12000.0,
                        }
                      ]
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
    
    @Test
    void rechazaTransaccionesVacias() throws Exception {
        mockMvc.perform(post("/clasificacion-transacciones")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "transacciones": [
                        {
                        },
                        {
                          "descripcion": "Pago de alquiler",
                          "valor": 12000.0,
                          "categoria": "Vivienda"
                        }
                      ]
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
