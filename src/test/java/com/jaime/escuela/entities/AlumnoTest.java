package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {
    private Alumno alumno() {
        Alumno a = Alumno.crear("Pedro", "Garcia", "Lopez");
        a.asignarDatosAcademicos("pedro@escuela.com", "1234567890");
        return a;
    }
    private Inscripcion conNota(String nota) {
        Inscripcion i = Inscripcion.crear();
        i.asignarDatosCalificacion(Calificacion.crear(new BigDecimal(nota)));
        return i;
    }
    @Test void crear_normalizaNombre() {
        Alumno a = Alumno.crear(" Pedro ", " Garcia ", " Lopez ");
        assertEquals("Pedro Garcia Lopez", a.obtenerNombreCompleto());
        assertEquals(LocalDate.now(), a.getFechaIngreso());
        assertTrue(a.getInscripciones().isEmpty());
    }
    @Test void crear_nombreNulo() {
        assertThrows(DatoInvalidoException.class, () -> Alumno.crear(null,"Garcia","Lopez"));
    }
    @Test void crear_paternoVacio() {
        assertThrows(DatoInvalidoException.class, () -> Alumno.crear("Pedro","","Lopez"));
    }
    @Test void crear_maternoVacio() {
        assertThrows(DatoInvalidoException.class, () -> Alumno.crear("Pedro","Garcia",""));
    }
    @Test void crear_nombreLargo() {
        assertThrows(DatoInvalidoException.class, () -> Alumno.crear("A".repeat(51),"Garcia","Lopez"));
    }
    @Test void asignar_normalizaEmail() {
        Alumno a = alumno();
        a.asignarDatosAcademicos(" PEDRO@ESCUELA.COM ","1234567890");
        assertEquals("pedro@escuela.com",a.getEmail());
        assertEquals("1234567890",a.getMatricula());
    }
    @Test void asignar_matriculaInvalida() {
        Alumno a = alumno();
        assertThrows(DatoInvalidoException.class, () -> a.asignarDatosAcademicos("pedro@escuela.com","123"));
    }
    @Test void asignar_emailNulo() {
        Alumno a = alumno();
        assertThrows(DatoInvalidoException.class, () -> a.asignarDatosAcademicos(null,"1234567890"));
    }
    @Test void cambio_mismosDatos() {
        assertFalse(alumno().cambioEnDatos(" Pedro ","Garcia","Lopez"));
    }
    @Test void cambio_datosDistintos() {
        assertTrue(alumno().cambioEnDatos("Pedro","Garcia","Perez"));
    }
    @Test void actualizar_valido() {
        Alumno a = alumno();
        a.actualizar("Juan","Perez","Ruiz","JUAN@ESCUELA.COM","0987654321");
        assertEquals("Juan Perez Ruiz",a.obtenerNombreCompleto());
        assertEquals("juan@escuela.com",a.getEmail());
        assertEquals("0987654321",a.getMatricula());
    }
    @Test void promedio_sinNotas() {
        assertEquals(new BigDecimal("0.00"),alumno().calcularPromedio());
    }
    @Test void promedio_ignoraNulos() {
        Alumno a = alumno();
        a.getInscripciones().add(conNota("8.00"));
        a.getInscripciones().add(Inscripcion.crear());
        a.getInscripciones().add(conNota("10.00"));
        assertEquals(new BigDecimal("9.00"),a.calcularPromedio());
    }
    @Test void promedio_redondeaDosDecimales() {
        Alumno a = alumno();
        a.getInscripciones().add(conNota("8"));
        a.getInscripciones().add(conNota("8"));
        a.getInscripciones().add(conNota("9"));
        assertEquals(new BigDecimal("8.33"),a.calcularPromedio());
    }
}
