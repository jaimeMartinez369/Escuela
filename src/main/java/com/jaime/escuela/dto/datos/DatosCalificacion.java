package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una calificacion")
public record DatosCalificacion(
        @Schema(description = "Nombre del curso", example = "Matematicas discretas")
        String curso,

        @Schema(description = "Periodo del curso", example = "2026-02")
        String periodo,

        @Schema(description = "Calificacion del curso", example = "8.0")
        BigDecimal calificacion
) {
}
