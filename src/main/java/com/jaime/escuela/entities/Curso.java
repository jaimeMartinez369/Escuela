package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.utils.StringCustomUtils;
import com.jaime.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CURSOS")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CURSO")
    private Long id;

    @Column(name = "NOMBRE", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "CREDITOS", precision = 2, scale = 0, nullable = false)
    private Integer creditos;

    @Builder.Default
    @OneToMany(mappedBy = "curso", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();


    public static Curso crear(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        return Curso.builder()
                .nombre(nombre.trim())
                .descripcion((descripcion))
                .creditos(creditos)
                .build();
    }

    public void actualizar(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        this.nombre = nombre.trim();
        this.descripcion = descripcion;
        this.creditos = creditos;
    }

    private static void validarDatos(String nombre, String descripcion, Integer creditos) {
        StringCustomUtils.validarNoVacio(nombre, "El nombre del curso es requerido");
        StringCustomUtils.validarTamanio(nombre, 1,100,"El nombre no debe exceder los 100 caracteres");
        if (descripcion != null && descripcion.length() > 200) {
            throw new DatoInvalidoException("La descripción no debe exceder los 200 caracteres");
        }
        ValoresNumericosUtils.validarEnteroPositivo(creditos, "Los créditos deben ser positivos");
        ValoresNumericosUtils.validarNumeroRequerido(creditos,"Los créditos son requeridos");
    }
}
