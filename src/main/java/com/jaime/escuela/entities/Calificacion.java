package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @Column(name = "CALIFICACION", nullable = false)
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
    private Inscripcion inscripcion;

    private static void validarDatos(BigDecimal calificacion) {
        if (calificacion == null)
            throw new DatoInvalidoException("La calificación es requerida");
        if (calificacion.compareTo(BigDecimal.ZERO) < 0 || calificacion.compareTo(BigDecimal.TEN) > 0)
            throw new DatoInvalidoException("La calificación debe estar entre 0 y 10");
    }

    public static Calificacion crear(BigDecimal calificacion) {
        validarDatos(calificacion);

        return Calificacion.builder()
                .calificacion(calificacion)
                .fechaRegistro(LocalDate.now())
                .build();
    }

    public void actualizar(Inscripcion inscripcion, BigDecimal calificacion) {
        validarDatos(calificacion);
        asignarDatosInscripcion(inscripcion);

        this.calificacion = calificacion;
        this.fechaRegistro = LocalDate.now();
    }

    public void asignarDatosInscripcion(Inscripcion inscripcion) {
        if (inscripcion == null)
            throw new DatoInvalidoException("La inscripción es requerida");
        this.inscripcion = inscripcion;
    }
}