package com.jaime.escuela.entities;

import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

@Entity
@Table(name = "HORARIOS")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;

    private static void validarDatos(DiaSemana dia, String horaInicio, String horaFin) {
        if (dia == null)
            throw new DatoInvalidoException("El día de la semana es requerido");

        StringCustomUtils.validarTamanio(horaInicio, 5, 5,
                "La hora de inicio es requerida y debe tener formato HH:mm");
        StringCustomUtils.validarTamanio(horaFin, 5, 5,
                "La hora de fin es requerida y debe tener formato HH:mm");

        LocalTime inicio;
        LocalTime fin;
        try {
            inicio = LocalTime.parse(horaInicio.trim());
            fin = LocalTime.parse(horaFin.trim());
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("Las horas deben tener el formato válido HH:mm (00:00 a 23:59)");
        }

        if (!fin.isAfter(inicio))
            throw new DatoInvalidoException("La hora de fin debe ser posterior a la hora de inicio");
    }

    public void asignarDatosGrupo(Grupo grupo) {
        if (grupo == null)
            throw new DatoInvalidoException("El grupo es requerido");
        this.grupo = grupo;
    }

    public void actualizar(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {
        validarDatos(dia, horaInicio, horaFin);
        asignarDatosGrupo(grupo);

        this.diaSemana = dia;
        this.horaInicio = horaInicio.trim();
        this.horaFin = horaFin.trim();
    }

    public static Horario crear(DiaSemana dia, String horaInicio, String horaFin) {
        validarDatos(dia, horaInicio, horaFin);

        return Horario.builder()
                .diaSemana(dia)
                .horaInicio(horaInicio.trim())
                .horaFin(horaFin.trim())
                .build();
    }

    public String obtenerHorario() {
        return this.getDiaSemana().getDescripcion() + " "
                + this.getHoraInicio() + " - "
                + this.getHoraFin();
    }
}