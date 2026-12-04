package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CursoTest {

    private Curso crearCurso() {
        return Curso.crear("Java", "Curso de Java", 8);
    }

    @Test
    void crear_datosValidos_retornaCurso() {

        // Arrange
        String nombre = "Java";
        String descripcion = "Curso de Java";
        Integer creditos = 8;

        // Act
        Curso curso = Curso.crear(nombre, descripcion, creditos);

        // Assert
        assertEquals(nombre, curso.getNombre());
        assertEquals(descripcion, curso.getDescripcion());
        assertEquals(creditos, curso.getCreditos());
        assertNotNull(curso.getGrupos());
        assertTrue(curso.getGrupos().isEmpty());
    }

    @Test
    void crear_nombreConEspacios_normalizaNombre() {

        // Arrange
        String nombre = "  Java  ";

        // Act
        Curso curso = Curso.crear(nombre, "Curso de Java", 8);

        // Assert
        assertEquals("Java", curso.getNombre());
    }

    @Test
    void crear_nombreNulo_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = null;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear(nombre, "Descripcion", 8)
        );
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear(nombre, "Descripcion", 8)
        );
    }

    @Test
    void crear_nombreConSoloEspacios_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "   ";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear(nombre, "Descripcion", 8)
        );
    }

    @Test
    void crear_nombreMayorA100Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "A".repeat(101);

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear(nombre, "Descripcion", 8)
        );
    }

    @Test
    void crear_descripcionNula_permiteRegistro() {

        // Arrange
        String descripcion = null;

        // Act
        Curso curso = Curso.crear("Java", descripcion, 8);

        // Assert
        assertNull(curso.getDescripcion());
    }

    @Test
    void crear_descripcionVacia_permiteRegistro() {

        // Arrange
        String descripcion = "";

        // Act
        Curso curso = Curso.crear("Java", descripcion, 8);

        // Assert
        assertEquals("", curso.getDescripcion());
    }

    @Test
    void crear_descripcionMayorA200Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String descripcion = "A".repeat(201);

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear("Java", descripcion, 8)
        );
    }

    @Test
    void crear_creditosNulos_lanzaDatoInvalidoException() {

        // Arrange
        Integer creditos = null;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear("Java", "Descripcion", creditos)
        );
    }

    @Test
    void crear_creditosCero_lanzaDatoInvalidoException() {

        // Arrange
        Integer creditos = 0;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear("Java", "Descripcion", creditos)
        );
    }

    @Test
    void crear_creditosNegativos_lanzaDatoInvalidoException() {

        // Arrange
        Integer creditos = -5;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Curso.crear("Java", "Descripcion", creditos)
        );
    }

    @Test
    void crear_valoresLimite_retornaCurso() {

        // Arrange
        String nombre = "A".repeat(100);
        String descripcion = "B".repeat(200);
        Integer creditos = 99;

        // Act
        Curso curso = Curso.crear(nombre, descripcion, creditos);

        // Assert
        assertEquals(100, curso.getNombre().length());
        assertEquals(200, curso.getDescripcion().length());
        assertEquals(99, curso.getCreditos());
    }

    @Test
    void actualizar_datosValidos_actualizaCurso() {

        // Arrange
        Curso curso = crearCurso();

        // Act
        curso.actualizar("  SQL  ", "Curso de SQL", 6);

        // Assert
        assertEquals("SQL", curso.getNombre());
        assertEquals("Curso de SQL", curso.getDescripcion());
        assertEquals(6, curso.getCreditos());
    }

    @Test
    void actualizar_nombreInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> curso.actualizar("", "Descripcion", 6)
        );

        assertEquals("Java", curso.getNombre());
        assertEquals(8, curso.getCreditos());
    }

    @Test
    void actualizar_descripcionInvalida_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        String descripcion = "A".repeat(201);

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> curso.actualizar("SQL", descripcion, 6)
        );

        assertEquals("Java", curso.getNombre());
        assertEquals("Curso de Java", curso.getDescripcion());
    }

    @Test
    void actualizar_creditosInvalidos_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> curso.actualizar("SQL", "Descripcion", 0)
        );

        assertEquals("Java", curso.getNombre());
        assertEquals(8, curso.getCreditos());
    }

    @Test
    void actualizar_descripcionNula_permiteActualizacion() {

        // Arrange
        Curso curso = crearCurso();

        // Act
        curso.actualizar("Java", null, 8);

        // Assert
        assertNull(curso.getDescripcion());
        assertEquals("Java", curso.getNombre());
        assertEquals(8, curso.getCreditos());
    }
}