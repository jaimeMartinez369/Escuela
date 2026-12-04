package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un grupo")
public record DatosGrupo(
        @Schema(description = "Nombre del curso", example = "Matematicas")
        String curso,

        @Schema(description = "Nombre completo del maestro", example = "jaime Martinez")
        String maestro,

        @Schema(description = "Nombre del aula", example = "Aula 101")
        String aula,

        @Schema(description = "Periodo", example = "2025-01")
        String periodo
) {
}

