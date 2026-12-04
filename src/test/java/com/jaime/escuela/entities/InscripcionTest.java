package com.jaime.escuela.entities;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;

class InscripcionTest {
    @Test
    void crear_fechaActual() {
        Inscripcion i = Inscripcion.crear(); assertEquals(LocalDate.now(),i.getFechaInscripcion()); assertNull(i.getCalificacion());
    }

    @Test
    void crear_fechaIndicada() {
        LocalDate fecha = LocalDate.of(2026,1,1); assertEquals(fecha,Inscripcion.crear(fecha).getFechaInscripcion());
    }

    @Test
    void crear_fechaNula() {
        assertEquals(LocalDate.now(),Inscripcion.crear(null).getFechaInscripcion());
    }

    @Test
    void asignarAlumno() {
        Inscripcion i = Inscripcion.crear(); Alumno a = alumno(); i.asignarDatosAlumno(a); assertSame(a,i.getAlumno());
    }

    @Test
    void alumnoNulo() {
        assertThrows(DatoInvalidoException.class, () -> Inscripcion.crear().asignarDatosAlumno(null));
    }

    @Test
    void asignarGrupo() {
        Inscripcion i = Inscripcion.crear(); Grupo g = grupo(); i.asignarDatosGrupo(g); assertSame(g,i.getGrupo());
    }

    @Test
    void grupoNulo() {
        assertThrows(DatoInvalidoException.class, () -> Inscripcion.crear().asignarDatosGrupo(null));
    }

    @Test
    void asignarCalificacion() {
        Inscripcion i = Inscripcion.crear(); Calificacion c = Calificacion.crear(BigDecimal.TEN); i.asignarDatosCalificacion(c); assertSame(c,i.getCalificacion());
    }

    @Test
    void quitarCalificacion() {
        Inscripcion i = Inscripcion.crear(); i.asignarDatosCalificacion(Calificacion.crear(BigDecimal.TEN)); i.asignarDatosCalificacion(null); assertNull(i.getCalificacion());
    }

    @Test
    void actualizar_valido() {
        Inscripcion i = Inscripcion.crear(); Alumno a = alumno(); Grupo g = grupo(); i.actualizar(a,g); assertSame(a,i.getAlumno()); assertSame(g,i.getGrupo());
    }

    @Test
    void actualizar_alumnoNulo() {
        assertThrows(DatoInvalidoException.class, () -> Inscripcion.crear().actualizar(null,grupo()));
    }

    @Test
    void actualizar_grupoNulo() {
        assertThrows(DatoInvalidoException.class, () -> Inscripcion.crear().actualizar(alumno(),null));
    }
}
