package com.jaime.escuela.dto.horarios;

import com.jaime.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record HorarioResponse(
        @Schema(description = "ID del horario")
        Long id,

        @Schema(description = "Datos del grupo")
        DatosGrupo grupo,

        @Schema(description = "Datos del horario", example = "Lunes 08:00 - 10:00")
        String horario
) {
}
