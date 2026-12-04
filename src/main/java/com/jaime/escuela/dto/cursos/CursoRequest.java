package com.jaime.escuela.dto.cursos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para crear un curso")
public record CursoRequest(
        @Schema(description = "Nombre del curso", example = "Java")
        @Size(min = 1, max = 100, message = "El Curso debe tener maximo 100 caracteres")
        @NotBlank(message = "El nombre del curso es requerido")
        String nombre,

        @Schema(description = "Descripcion del curso", example = "Curso de Java")
        @Size(max = 200, message = "La descripcion debe tener máximo 200 caracteres")
        String descripcion,

        @Schema(description = "Creditos del curso", example = "7")
        @Positive(message = "Los créditos deben de ser mayores a 0")
        @NotNull(message = "Los creditos del curso son requeridos")
        @Digits(integer = 2, fraction = 0, message = "Los creditos deben de tener máximo 2 dígitos")
        Integer creditos
) {
}
