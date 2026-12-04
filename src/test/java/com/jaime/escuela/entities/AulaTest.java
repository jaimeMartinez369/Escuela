package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AulaTest {

    private Aula crearAula() {
        return Aula.crear("Aula 101", 30);
    }

    @Test
    void crear_datosValidos_retornaAula() {

        // Arrange
        String nombre = "Aula 101";
        Integer capacidad = 30;

        // Act
        Aula aula = Aula.crear(nombre, capacidad);

        // Assert
        assertEquals(nombre, aula.getNombre());
        assertEquals(capacidad, aula.getCapacidad());
        assertNotNull(aula.getGrupos());
        assertTrue(aula.getGrupos().isEmpty());
    }

    @Test
    void crear_nombreConEspacios_normalizaNombre() {

        // Arrange
        String nombre = "  Aula 101  ";

        // Act
        Aula aula = Aula.crear(nombre, 30);

        // Assert
        assertEquals("Aula 101", aula.getNombre());
    }

    @Test
    void crear_nombreNulo_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = null;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear(nombre, 30)
        );
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear(nombre, 30)
        );
    }

    @Test
    void crear_nombreMenorA2Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "A";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear(nombre, 30)
        );
    }

    @Test
    void crear_nombreMayorA30Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "A".repeat(31);

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear(nombre, 30)
        );
    }

    @Test
    void crear_capacidadNula_lanzaDatoInvalidoException() {

        // Arrange
        Integer capacidad = null;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear("Aula 101", capacidad)
        );
    }

    @Test
    void crear_capacidadCero_lanzaDatoInvalidoException() {

        // Arrange
        Integer capacidad = 0;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear("Aula 101", capacidad)
        );
    }

    @Test
    void crear_capacidadNegativa_lanzaDatoInvalidoException() {

        // Arrange
        Integer capacidad = -10;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Aula.crear("Aula 101", capacidad)
        );
    }

    @Test
    void crear_valoresMinimos_retornaAula() {

        // Arrange
        String nombre = "A1";
        Integer capacidad = 1;

        // Act
        Aula aula = Aula.crear(nombre, capacidad);

        // Assert
        assertEquals("A1", aula.getNombre());
        assertEquals(1, aula.getCapacidad());
    }

    @Test
    void actualizar_datosValidos_actualizaAula() {

        // Arrange
        Aula aula = crearAula();

        // Act
        aula.actualizar("  Aula 202  ", 50);

        // Assert
        assertEquals("Aula 202", aula.getNombre());
        assertEquals(50, aula.getCapacidad());
    }

    @Test
    void actualizar_nombreInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> aula.actualizar("A", 50)
        );

        assertEquals("Aula 101", aula.getNombre());
        assertEquals(30, aula.getCapacidad());
    }

    @Test
    void actualizar_capacidadInvalida_lanzaDatoInvalidoException() {

        // Arrange
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> aula.actualizar("Aula 202", 0)
        );

        assertEquals("Aula 101", aula.getNombre());
        assertEquals(30, aula.getCapacidad());
    }

    @Test
    void actualizar_capacidadNula_lanzaDatoInvalidoException() {

        // Arrange
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> aula.actualizar("Aula 202", null)
        );

        assertEquals(30, aula.getCapacidad());
    }
}