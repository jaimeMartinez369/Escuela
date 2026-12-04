package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record DatosHorario(
        @Schema(description = "Lista de horarios")
        String datosHorario
) {
}
