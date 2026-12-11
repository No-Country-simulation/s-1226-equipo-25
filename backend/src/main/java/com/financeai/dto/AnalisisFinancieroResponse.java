package com.financeai.dto;

import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class AnalisisFinancieroResponse {
    
    private String perfilFinanciero;
    private Double probabilidad;
    private Map<String,Double> resumenGastos;
    private Indicadores indicadores;
    private List<String> recomendaciones;
    
}
