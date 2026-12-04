package com.jaime.escuela.dto.alumnos;

import com.jaime.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Detalle de un Alumno")
public record AlumnoResponse(
        @Schema(description = "ID del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre del alumno", example = "jaime")
        String nombre,

        @Schema(description = "Email del alumno", example = "tr.2026.jaime.martinez.lopez.maloja2601@escuela.com.mx")
        String email,

        @Schema(description = "Matricula del alumno", example = "MALOJA2601")
        String matricula,

        @Schema(description = "Fecha Ingreso del alumno", example = "23/11/2026")
        String fechaIngreso,

        @Schema(description = "Datos calificacion", example = "detalles...")
        List<DatosCalificacion> calificaciones,

        @Schema(description = "Promedio del alumno", example = "9.7")
        BigDecimal promedio
) {
}
