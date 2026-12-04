package com.jaime.escuela.controllers;

import com.jaime.escuela.dto.calificaciones.CalificacionRequest;
import com.jaime.escuela.dto.calificaciones.CalificacionResponse;
import com.jaime.escuela.services.calificaciones.CalificacionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificaciones")
@Tag(name = "API Calificaciones", description = "Métodos para gestión de calificaciones")
public class CalificacionController extends CrudController<CalificacionRequest, CalificacionResponse, CalificacionService> {


    public CalificacionController(CalificacionService service) {
        super(service);
    }
}
