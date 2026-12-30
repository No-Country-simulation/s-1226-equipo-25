package com.financeai.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.financeai.exception.GlobalExceptionHandler;
import com.financeai.motor.MotorAnalisisFinanciero;
import com.financeai.service.AnalisisFinancieroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AnalisisFinancieroControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AnalisisFinancieroController controller =
                new AnalisisFinancieroController(new AnalisisFinancieroService(new MotorAnalisisFinanciero()));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private org.springframework.test.web.servlet.ResultActions perform(String json) throws Exception {
        return mockMvc.perform(post("/analisis-financiero")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void respuesta200_conContratoV11() throws Exception {
        String json = """
                {
                  "ingreso_mensual": 2000,
                  "nivel_endeudamiento": 10,
                  "frecuencia_ahorro": "Alta",
                  "transacciones": [{"descripcion": "Mercado", "valor": 800}]
                }
                """;

        perform(json)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil_financiero").value("Saludable"))
                .andExpect(jsonPath("$.probabilidad").value(nullValue()))
                .andExpect(jsonPath("$.motivo").value(
                        "Estás Saludable: gastas el 40% de tu ingreso y tus deudas son bajas."))
                .andExpect(jsonPath("$.resumen_gastos.sin_clasificar").value(800.0))
                .andExpect(jsonPath("$.indicadores.frecuencia_ahorro").value("Alta"))
                .andExpect(jsonPath("$.indicadores.nivel_endeudamiento").value(10.0))
                .andExpect(jsonPath("$.recomendaciones[0]").value(containsString("Mantén tu ritmo de ahorro")));
    }

    @Test
    void ingresoIgualACero_responde400() throws Exception {
        perform("""
                {
                  "ingreso_mensual": 0,
                  "nivel_endeudamiento": 10,
                  "frecuencia_ahorro": "Alta",
                  "transacciones": [{"descripcion": "Mercado", "valor": 800}]
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.ingreso_mensual").exists());
    }

    @Test
    void endeudamientoMayorA100_responde400() throws Exception {
        perform("""
                {
                  "ingreso_mensual": 2000,
                  "nivel_endeudamiento": 101,
                  "frecuencia_ahorro": "Alta",
                  "transacciones": [{"descripcion": "Mercado", "valor": 800}]
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.nivel_endeudamiento").exists());
    }

    @Test
    void frecuenciaInvalida_responde400() throws Exception {
        perform("""
                {
                  "ingreso_mensual": 2000,
                  "nivel_endeudamiento": 10,
                  "frecuencia_ahorro": "SIEMPRE",
                  "transacciones": [{"descripcion": "Mercado", "valor": 800}]
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.frecuencia_ahorro").exists());
    }

    @Test
    void valorDeTransaccionIgualACero_responde400() throws Exception {
        perform("""
                {
                  "ingreso_mensual": 2000,
                  "nivel_endeudamiento": 10,
                  "frecuencia_ahorro": "Alta",
                  "transacciones": [{"descripcion": "Mercado", "valor": 0}]
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listaDeTransaccionesVacia_responde400() throws Exception {
        perform("""
                {
                  "ingreso_mensual": 2000,
                  "nivel_endeudamiento": 10,
                  "frecuencia_ahorro": "Alta",
                  "transacciones": []
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.transacciones").exists());
    }

    @Test
    void jsonMalFormado_responde400() throws Exception {
        perform("{esto no es json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
