package com.jaime.escuela.entities;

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
@Table(name = "AULAS")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AULA")
    private Long id;

    @Column(name = "NOMBRE", length = 30, nullable = false, unique = true)
    private String nombre;

    @Column(name = "CAPACIDAD", precision = 4, scale = 0, nullable = false)
    private Integer capacidad;

    @Builder.Default
    @OneToMany(mappedBy = "aula", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();



    public static Aula crear(String nombre, Integer capacidad) {
        validarDatos(nombre, capacidad);

        return Aula.builder()
                .nombre(nombre.trim())
                .capacidad(capacidad)
                .build();
    }

    public void actualizar(String nombre, Integer capacidad) {
        validarDatos(nombre, capacidad);

        this.nombre = nombre.trim();
        this.capacidad = capacidad;
    }

    public static void validarDatos(String nombre, Integer capacidad){
        StringCustomUtils.validarTamanio(nombre, 2, 30, "El nombre debe tener entre 2 y 30 caracteres");
        ValoresNumericosUtils.validarNumeroRequerido(capacidad, "Capacidad es requerido");
        ValoresNumericosUtils.validarEnteroPositivo(capacidad, "Capacidad debe ser mayor que 0");
    }
}
