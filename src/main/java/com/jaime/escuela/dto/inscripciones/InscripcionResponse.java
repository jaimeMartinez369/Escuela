package com.jaime.escuela.dto.inscripciones;

import com.jaime.escuela.dto.datos.DatosAlumno;
import com.jaime.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una inscripción")
public record InscripcionResponse(
        @Schema(description = "ID de la inscripción", example = "1")
        Long id,

        @Schema(description = "Datos del alumno", example = "Datos del alumno...")
        DatosAlumno alumno,

        @Schema(description = "Datos del grupo", example = "Datos del grupo")
        DatosGrupo grupo,

        @Schema(description = "Calificación asignada (null si aún no ha sido calificado)", example = "9.5")
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripción en formato dd/MM/yyyy", example = "23/11/2026")
        String fechaInscripcion
) {
}