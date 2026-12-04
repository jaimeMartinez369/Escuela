package com.jaime.escuela.dto.aulas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para crear un aula")
public record AulaRequest(

        @Schema(description = "Nombre único del aula", example = "Aula 101")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 30, message = "El nombre no puede exceder 30 caracteres")
        String nombre,

        @Schema(description = "Capacidad máxima de alumnos", example = "30")
        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser positiva")
        Integer capacidad
) {}