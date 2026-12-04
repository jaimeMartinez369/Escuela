package com.jaime.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un maestro")
public record DatosMaestro(
        @Schema(description = "Nombre completo del maestro", example = "jaime Martinez")
        String nombre,

        @Schema(description = "Email del maestro", example = "Martinezjaime@gmail.com")
        String email,

        @Schema(description = "Telefono del maestro", example = "9531233847")
        String telefono
) {
}
