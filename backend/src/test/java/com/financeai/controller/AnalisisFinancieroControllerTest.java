package com.financeai.controller;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.service.AnalisisFinancieroService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.TEXT_EVENT_STREAM;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@WebMvcTest(AnalisisFinancieroController.class)
public class AnalisisFinancieroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalisisFinancieroService service;

    @Test
    void aceptaAnalisisFinancieroValido() throws Exception {

        AnalisisFinancieroResponse response
                = new AnalisisFinancieroResponse();

        when(service.analizar(any(AnalisisFinancieroRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                        "frecuencia_ahorro": "ALTA",
                        "ingreso_mensual": 400000,
                        "nivel_endeudamiento": 40,
                        "transacciones": [
                            {
                                "descripcion": "Compras supermercado",
                                "valor": 1500
                            }
                        ]
                    }
                    """))
                .andExpect(status().isOk());

        verify(service).analizar(any(AnalisisFinancieroRequest.class));
    }

    @Test
    void rechazaAnalisisFinancieroInvalido() throws Exception {

        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                        "frecuencia_ahorro": "Probando",
                        "ingreso_mensual": 400000,
                        "nivel_endeudamiento": 40,
                        "transacciones": [
                            {
                                "descripcion": "Compras supermercado",
                                "valor": 1500
                            }
                        ]
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void rechazaBodyVacio() throws Exception {
        mockMvc.perform(post("/analisis-financiero")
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
        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                     "frecuencia_ahorro": "Probando",
                     "ingreso_mensual": 400000,
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void rechazaTransaccionInvalida() throws Exception {
        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                        "frecuencia_ahorro": "Probando",
                        "ingreso_mensual": 400000,
                        "nivel_endeudamiento": 40,
                        "transacciones": [
                            {
                                "descripcion": "",
                                "valor": 1500
                            }
                        ]
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void rechazaTransaccionVacia() throws Exception {
        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                        "frecuencia_ahorro": "Probando",
                        "ingreso_mensual": 400000,
                        "nivel_endeudamiento": 40,
                        "transacciones": []
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void aceptaAnalisisConProgresoValido() throws Exception {

        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .accept(TEXT_EVENT_STREAM)
                .content("""
                {
                    "frecuencia_ahorro": "ALTA",
                    "ingreso_mensual": 400000,
                    "nivel_endeudamiento": 40,
                    "transacciones": [
                        {
                            "descripcion": "Compras supermercado",
                            "valor": 1500
                        }
                    ]
                }
                """))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted());

        verify(service).analizarConProgreso(
                any(AnalisisFinancieroRequest.class),
                any(SseEmitter.class)
        );
    }

    @Test
    void rechazaAnalisisConProgresoInvalido() throws Exception {

        mockMvc.perform(post("/analisis-financiero")
                .contentType(APPLICATION_JSON)
                .accept(TEXT_EVENT_STREAM)
                .content("""
                {
                    "frecuencia_ahorro": "Probando",
                    "ingreso_mensual": 400000,
                    "nivel_endeudamiento": 40,
                    "transacciones": [
                        {
                            "descripcion": "Compras supermercado",
                            "valor": 1500
                        }
                    ]
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(request().asyncNotStarted());

        verifyNoInteractions(service);
    }
}
