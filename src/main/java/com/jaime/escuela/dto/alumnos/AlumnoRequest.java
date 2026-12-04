package com.jaime.escuela.dto.alumnos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o registrar a un alumno")
public record AlumnoRequest(

        @Schema(description = "Nombre del alumno", example = "jaime")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido Paterno del alumno", example = "Martinez")
        @Size(min = 1, max = 50, message = "El Apellido Paterno debe de tener entre 1 y 50 caracteres")
        @NotBlank(message = "El apellido paterno es requerido")
        String apellidoPaterno,

        @Schema(description = "Apellido Materno del alumno", example = "lopez")
        @Size(min = 1, max = 50, message = "El Apellido Materno debe de tener entre 1 y 50 caracteres")
        @NotBlank(message = "El apellido materno es requerido")
        String apellidoMaterno

) {}
