package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrupoTest {

    private Curso crearCurso() {
        return Curso.crear("Java", "Curso de Java", 8);
    }

    private Maestro crearMaestro() {
        return Maestro.crear(
                "Carlos", "Garcia", "Lopez",
                "carlos@escuela.com", "1234567890"
        );
    }

    private Aula crearAula() {
        return Aula.crear("Aula 101", 30);
    }

    @Test
    void crear_periodoValido_retornaGrupo() {
        // Arrange
        String periodo = "2026-01";

        // Act
        Grupo grupo = Grupo.crear(periodo);

        // Assert
        assertEquals(periodo, grupo.getPeriodo());
        assertNotNull(grupo.getHorarios());
        assertNotNull(grupo.getInscripciones());
        assertTrue(grupo.getHorarios().isEmpty());
        assertTrue(grupo.getInscripciones().isEmpty());
    }

    @Test
    void crear_periodoNulo_lanzaExcepcion() {
        // Arrange
        String periodo = null;

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoVacio_lanzaExcepcion() {
        // Arrange
        String periodo = "";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoFormatoIncorrecto_lanzaExcepcion() {
        // Arrange
        String periodo = "01-2026";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoMesCero_lanzaExcepcion() {
        // Arrange
        String periodo = "2026-00";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoMes13_lanzaExcepcion() {
        // Arrange
        String periodo = "2026-13";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoMesSinCero_lanzaExcepcion() {
        // Arrange
        String periodo = "2026-1";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));
    }

    @Test
    void crear_periodoDiciembre_retornaGrupo() {
        // Arrange
        String periodo = "2026-12";

        // Act
        Grupo grupo = Grupo.crear(periodo);

        // Assert
        assertEquals(periodo, grupo.getPeriodo());
    }

    @Test
    void asignarCurso_cursoValido_asignaCurso() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = crearCurso();

        // Act
        grupo.asignarCurso(curso);

        // Assert
        assertSame(curso, grupo.getCurso());
    }

    @Test
    void asignarCurso_cursoNulo_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act + Assert
        DatoInvalidoException error = assertThrows(
                DatoInvalidoException.class,
                () -> grupo.asignarCurso(null));

        assertEquals("El curso es requerido", error.getMessage());
    }

    @Test
    void asignarMaestro_maestroValido_asignaMaestro() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Maestro maestro = crearMaestro();

        // Act
        grupo.asignarMaestro(maestro);

        // Assert
        assertSame(maestro, grupo.getMaestro());
    }

    @Test
    void asignarMaestro_maestroNulo_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act + Assert
        DatoInvalidoException error = assertThrows(
                DatoInvalidoException.class,
                () -> grupo.asignarMaestro(null));

        assertEquals("El maestro es requerido", error.getMessage());
    }

    @Test
    void asignarAula_aulaValida_asignaAula() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Aula aula = crearAula();

        // Act
        grupo.asignarAula(aula);

        // Assert
        assertSame(aula, grupo.getAula());
    }

    @Test
    void asignarAula_aulaNula_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act + Assert
        DatoInvalidoException error = assertThrows(
                DatoInvalidoException.class,
                () -> grupo.asignarAula(null));

        assertEquals("El aula es requerida", error.getMessage());
    }

    @Test
    void actualizar_datosValidos_actualizaGrupo() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        // Act
        grupo.actualizar(curso, maestro, aula, "2026-02");

        // Assert
        assertSame(curso, grupo.getCurso());
        assertSame(maestro, grupo.getMaestro());
        assertSame(aula, grupo.getAula());
        assertEquals("2026-02", grupo.getPeriodo());
    }

    @Test
    void actualizar_periodoInvalido_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(
                        curso, maestro, aula, "2026-15"));

        assertEquals("2026-01", grupo.getPeriodo());
    }

    @Test
    void actualizar_cursoNulo_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(
                        null, maestro, aula, "2026-02"));
    }

    @Test
    void actualizar_maestroNulo_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = crearCurso();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(
                        curso, null, aula, "2026-02"));
    }

    @Test
    void actualizar_aulaNula_lanzaExcepcion() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(
                        curso, maestro, null, "2026-02"));
    }
}