package com.jaime.escuela.dto.calificaciones;

import com.jaime.escuela.dto.datos.DatosInscripcion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una calificación")
public record CalificacionResponse(
        @Schema(description = "ID de la calificación", example = "2")
        Long id,

        @Schema(description = "Datos de la inscripción")
        DatosInscripcion inscripcion,

        @Schema(description = "Calificación obtenida", example = "9")
        BigDecimal calificacion,

        @Schema(description = "Fecha de registro de la calificación en formato dd/MM/yyyy", example = "11/02/2026")
        String fechaRegistro
) {
}