package com.jaime.escuela.entities;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;

class CalificacionTest {
    @Test
    void crear_cero() {
        Calificacion c = Calificacion.crear(BigDecimal.ZERO); assertEquals(BigDecimal.ZERO,c.getCalificacion()); assertEquals(LocalDate.now(),c.getFechaRegistro());
    }

    @Test
    void crear_diez() {
        Calificacion c = Calificacion.crear(BigDecimal.TEN); assertEquals(BigDecimal.TEN,c.getCalificacion()); assertEquals(LocalDate.now(),c.getFechaRegistro());
    }

    @Test
    void crear_decimal() {
        Calificacion c = Calificacion.crear(new BigDecimal("8.50")); assertEquals(new BigDecimal("8.50"),c.getCalificacion()); assertEquals(LocalDate.now(),c.getFechaRegistro());
    }

    @Test
    void crear_nulo() {
        assertThrows(DatoInvalidoException.class, () -> Calificacion.crear(null));
    }

    @Test
    void crear_negativo() {
        assertThrows(DatoInvalidoException.class, () -> Calificacion.crear(new BigDecimal("-0.01")));
    }

    @Test
    void crear_mayorDiez() {
        assertThrows(DatoInvalidoException.class, () -> Calificacion.crear(new BigDecimal("10.01")));
    }

    @Test
    void asignarInscripcion() {
        Calificacion c = Calificacion.crear(BigDecimal.TEN); Inscripcion i = inscripcion(); c.asignarDatosInscripcion(i); assertSame(i,c.getInscripcion());
    }

    @Test
    void inscripcionNula() {
        assertThrows(DatoInvalidoException.class, () -> Calificacion.crear(BigDecimal.TEN).asignarDatosInscripcion(null));
    }

    @Test
    void actualizar_valido() {
        Calificacion c = Calificacion.crear(BigDecimal.ZERO); Inscripcion i = inscripcion(); c.actualizar(i,BigDecimal.TEN); assertSame(i,c.getInscripcion()); assertEquals(BigDecimal.TEN,c.getCalificacion()); assertEquals(LocalDate.now(),c.getFechaRegistro());
    }

    @Test
    void actualizar_notaInvalida() {
        Calificacion c = Calificacion.crear(BigDecimal.ZERO);
        assertThrows(DatoInvalidoException.class, () -> c.actualizar(inscripcion(),new BigDecimal("11")));
        assertEquals(BigDecimal.ZERO,c.getCalificacion());
    }

    @Test
    void actualizar_inscripcionNula() {
        assertThrows(DatoInvalidoException.class, () -> Calificacion.crear(BigDecimal.TEN).actualizar(null,BigDecimal.ZERO));
    }
}
