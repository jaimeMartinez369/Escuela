package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
        name = "GRUPO_CU_MA_AU_PE_UK",
        columnNames = { "ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO" }
))
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Horario> horarios = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();

    private static void validarPeriodo(String periodo) {
        StringCustomUtils.validarTamanio(periodo, 7, 7,
                "El periodo es requerido y debe tener el formato yyyy-MM");

        if (!periodo.trim().matches("^\\d{4}-(0[1-9]|1[0-2])$"))
            throw new DatoInvalidoException("El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01");
    }

    public static Grupo crear(String periodo) {
        validarPeriodo(periodo);

        return Grupo.builder()
                .periodo(periodo.trim())
                .build();
    }

    public void actualizar(Curso curso, Maestro maestro, Aula aula, String periodo) {
        validarPeriodo(periodo);
        asignarCurso(curso);
        asignarMaestro(maestro);
        asignarAula(aula);
        this.periodo = periodo.trim();
    }

    public void asignarCurso(Curso curso) {
        if (curso == null)
            throw new DatoInvalidoException("El curso es requerido");
        this.curso = curso;
    }

    public void asignarMaestro(Maestro maestro) {
        if (maestro == null)
            throw new DatoInvalidoException("El maestro es requerido");
        this.maestro = maestro;
    }

    public void asignarAula(Aula aula) {
        if (aula == null)
            throw new DatoInvalidoException("El aula es requerida");
        this.aula = aula;
    }
}