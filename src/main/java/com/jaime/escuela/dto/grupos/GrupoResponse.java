package com.jaime.escuela.dto.grupos;

import com.jaime.escuela.dto.datos.DatosAula;
import com.jaime.escuela.dto.datos.DatosCurso;
import com.jaime.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Detalle de un grupo")
public record GrupoResponse(
        @Schema(description = "ID del grupo", example = "1")
        Long id,

        @Schema(description = "Datos del curso", example = "Datos del curso...")
        DatosCurso curso,

        @Schema(description = "Datos del maestro", example = "Datos del maestro...")
        DatosMaestro maestro,

        @Schema(description = "Datos del aula", example = "Datos del aula...")
        DatosAula aula,

        @Schema(description = "Horarios asignados", example = "Datos de los horarios")
        List<String> horarios,

        @Schema(description = "Periodo", example = "2026-01")
        String periodo
) {
}