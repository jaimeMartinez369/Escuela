package com.jaime.escuela.controllers;

import com.jaime.escuela.dto.inscripciones.InscripcionRequest;
import com.jaime.escuela.dto.inscripciones.InscripcionResponse;
import com.jaime.escuela.services.inscripciones.InscripcionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inscripciones")
@Tag(name = "API Inscripciones", description = "Métodos para gestión de inscripciones")
public class InscripcionController extends CrudController<InscripcionRequest, InscripcionResponse, InscripcionService>{

    public InscripcionController(InscripcionService service) {
        super(service);
    }
}
