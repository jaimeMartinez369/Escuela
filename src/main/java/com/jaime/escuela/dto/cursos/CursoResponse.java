package com.jaime.escuela.dto.cursos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un curso")
public record CursoResponse(
        @Schema(description = "ID de curso", example = "1")
        Long id,

        @Schema(description = "Nombre del curso", example = "Java")
        String nombre,

        @Schema(description = "Descripcion del curso", example = "Curso de Java")
        String descripcion,

        @Schema(description = "Creditos del curso", example = "7")
        Integer creditos
) {
}
