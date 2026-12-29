package com.financeai.controller;

import com.financeai.dto.AnalisisFinancieroRequest;
import com.financeai.dto.AnalisisFinancieroResponse;
import com.financeai.service.AnalisisFinancieroService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/analisis-financiero")
public class AnalisisFinancieroController {
    
    private final AnalisisFinancieroService service;
    
    public AnalisisFinancieroController(AnalisisFinancieroService service){
        this.service = service;
    }
    
    @PostMapping
    public AnalisisFinancieroResponse analizarFinanzas(
    @Valid @RequestBody AnalisisFinancieroRequest request){
        return service.analizar(request);
    }
    
    @PostMapping(
        produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter analizarConProgreso(
        @Valid @RequestBody AnalisisFinancieroRequest request
    ) {
        SseEmitter emitter = new SseEmitter(60000L);

        service.analizarConProgreso(request, emitter);

        return emitter;
    }
}
