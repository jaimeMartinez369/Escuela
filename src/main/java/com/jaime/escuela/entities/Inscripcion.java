package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "INSCRIPCIONES", uniqueConstraints = @UniqueConstraint(
        name = "INSCRIPCION_ALU_GRU_UK",
        columnNames = { "ID_ALUMNO", "ID_GRUPO" }
))
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_INSCRIPCION")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ALUMNO", nullable = false)
    private Alumno alumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Builder.Default
    @Column(name = "FECHA_INSCRIPCION")
    private LocalDate fechaInscripcion = LocalDate.now();

    @OneToOne(mappedBy = "inscripcion")
    private Calificacion calificacion;

    public static Inscripcion crear() {
        return Inscripcion.builder()
                .fechaInscripcion(LocalDate.now())
                .build();
    }

    public static Inscripcion crear(LocalDate fechaInscripcion) {
        return Inscripcion.builder()
                .fechaInscripcion(fechaInscripcion != null ? fechaInscripcion : LocalDate.now())
                .build();
    }

    public void actualizar(Alumno alumno, Grupo grupo) {
        asignarDatosAlumno(alumno);
        asignarDatosGrupo(grupo);
    }

    public void asignarDatosAlumno(Alumno alumno) {
        if (alumno == null)
            throw new DatoInvalidoException("El alumno es requerido");
        this.alumno = alumno;
    }

    public void asignarDatosGrupo(Grupo grupo) {
        if (grupo == null)
            throw new DatoInvalidoException("El grupo es requerido");
        this.grupo = grupo;
    }

    public void asignarDatosCalificacion(Calificacion calificacion) {
        this.calificacion = calificacion;
    }
}