package com.financeai.controller;

import com.financeai.dto.ClasificacionTransaccionesRequest;
import com.financeai.dto.ClasificacionTransaccionesResponse;
import com.financeai.service.ClasificacionTransaccionesService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/clasificacion-transacciones")
public class ClasificacionTransaccionesController {
    
    private final ClasificacionTransaccionesService service;
    
    public ClasificacionTransaccionesController(ClasificacionTransaccionesService service){
        this.service = service;
    }
    
    @PostMapping
    public ClasificacionTransaccionesResponse analizarFinanzas(
    @Valid @RequestBody ClasificacionTransaccionesRequest request){
        return service.clasificar(request);
    }
    
    @PostMapping(
        produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter clasificarConProgreso(
        @Valid @RequestBody ClasificacionTransaccionesRequest request
    ) {
        SseEmitter emitter = new SseEmitter(60000L);

        service.clasificarConProgreso(request, emitter);

        return emitter;
    }
}
