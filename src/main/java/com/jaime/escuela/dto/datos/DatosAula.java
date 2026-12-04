package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos del aula")
public record DatosAula(
        @Schema(description = "Nombre del aula", example = "Aula 101")
        String nombre,

        @Schema(description = "Capacidad del aula", example = "30")
        Integer capacidad
) {
}