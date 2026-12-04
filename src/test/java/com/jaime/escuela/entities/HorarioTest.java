package com.jaime.escuela.entities;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;

class HorarioTest {
    @Test
    void crear_valido() {
        Horario h = Horario.crear(DiaSemana.LUNES,"08:00","10:00");
        assertEquals("Lunes 08:00 - 10:00",h.obtenerHorario());
        assertEquals(DiaSemana.LUNES,h.getDiaSemana());
    }

    @Test
    void diaNulo() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(null,"08:00","10:00"));
    }

    @Test
    void inicioNulo() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,null,"10:00"));
    }

    @Test
    void finNulo() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,"08:00",null));
    }

    @Test
    void formatoInvalido() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,"8:00","10:00"));
    }

    @Test
    void horaInvalida() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,"25:00","26:00"));
    }

    @Test
    void horasIguales() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,"08:00","08:00"));
    }

    @Test
    void finAnterior() {
        assertThrows(DatoInvalidoException.class, () -> Horario.crear(DiaSemana.LUNES,"10:00","08:00"));
    }

    @Test
    void asignarGrupo() {
        Horario h = Horario.crear(DiaSemana.LUNES,"08:00","10:00");
        Grupo g = grupo(); h.asignarDatosGrupo(g); assertSame(g,h.getGrupo());
    }

    @Test
    void grupoNulo() {
        Horario h = Horario.crear(DiaSemana.LUNES,"08:00","10:00");
        assertThrows(DatoInvalidoException.class, () -> h.asignarDatosGrupo(null));
    }

    @Test
    void actualizar_valido() {
        Horario h = Horario.crear(DiaSemana.LUNES,"08:00","10:00");
        Grupo g = grupo(); h.actualizar(g,DiaSemana.MARTES,"10:00","11:00");
        assertSame(g,h.getGrupo()); assertEquals("Martes 10:00 - 11:00",h.obtenerHorario());
    }

    @Test
    void actualizar_invalido() {
        Horario h = Horario.crear(DiaSemana.LUNES,"08:00","10:00");
        assertThrows(DatoInvalidoException.class, () -> h.actualizar(grupo(),DiaSemana.LUNES,"10:00","08:00"));
        assertEquals("08:00",h.getHoraInicio());
    }
}
