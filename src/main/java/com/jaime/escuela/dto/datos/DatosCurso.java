package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un curso")
public record DatosCurso(

        @Schema(description = "Nombre del curso", example = "Matematicas")
        String nombre,

        @Schema(description = "Descripción del curso", example = "Curso de matemáticas")
        String descripcion,

        @Schema(description = "Créditos del curso", example = "7")
        Integer creditos
) {}
