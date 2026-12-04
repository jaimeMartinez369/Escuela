package com.jaime.escuela.controllers;

import com.jaime.escuela.dto.grupos.GrupoRequest;
import com.jaime.escuela.dto.grupos.GrupoResponse;
import com.jaime.escuela.services.grupos.GrupoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/grupos")
@Tag(name = "API Grupos", description = "Métodos para gestión de grupos")
public class GrupoController extends CrudController<GrupoRequest, GrupoResponse, GrupoService> {
    public GrupoController(GrupoService service) {
        super(service);
    }
}
