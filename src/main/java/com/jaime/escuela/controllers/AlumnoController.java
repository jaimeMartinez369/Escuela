package com.jaime.escuela.controllers;

import com.jaime.escuela.dto.alumnos.AlumnoRequest;
import com.jaime.escuela.dto.alumnos.AlumnoResponse;
import com.jaime.escuela.services.alumnos.AlumnoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/alumnos")
@Tag(name= "API Alumnos", description = "Metodos para gestion de alumnos")

public class AlumnoController extends CrudController<AlumnoRequest, AlumnoResponse, AlumnoService> {
    public AlumnoController(AlumnoService service){
        super(service);
    }
}
