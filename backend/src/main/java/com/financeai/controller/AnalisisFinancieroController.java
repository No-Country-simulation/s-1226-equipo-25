package com.financeai.controller;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.service.AnalisisFinancieroService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analisis-financiero")
public class AnalisisFinancieroController {
    
    private final AnalisisFinancieroService service;
    
    public AnalisisFinancieroController(AnalisisFinancieroService service){
        this.service = service;
    }
    
    @PostMapping
    public AnalisisFinancieroResponse analizarFinanzas(
    @RequestBody AnalisisFinancieroRequest request){
        return service.analizar(request);
    }
    
}
