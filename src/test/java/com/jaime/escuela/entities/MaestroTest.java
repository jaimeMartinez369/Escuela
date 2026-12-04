package com.jaime.escuela.entities;

import com.jaime.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaestroTest {

    private Maestro crearMaestro() {

        return Maestro.crear(
                "Carlos",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );
    }

    // =========================================
    // CREAR
    // =========================================

    @Test
    void crear_datosValidos_retornaMaestroNormalizado() {

        // Arrange
        String nombre = "  Carlos  ";
        String paterno = "  Garcia  ";
        String materno = "  Lopez  ";
        String email = "  CARLOS@ESCUELA.COM  ";
        String telefono = "1234567890";

        // Act
        Maestro maestro = Maestro.crear(
                nombre, paterno, materno, email, telefono
        );

        // Assert
        assertEquals("Carlos", maestro.getNombre());
        assertEquals("Garcia", maestro.getApellidoPaterno());
        assertEquals("Lopez", maestro.getApellidoMaterno());
        assertEquals("carlos@escuela.com", maestro.getEmail());
        assertEquals("1234567890", maestro.getTelefono());
        assertNotNull(maestro.getGrupos());
        assertTrue(maestro.getGrupos().isEmpty());
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        nombre,
                        "Garcia",
                        "Lopez",
                        "carlos@escuela.com",
                        "1234567890"
                )
        );
    }

    @Test
    void crear_apellidoPaternoVacio_lanzaDatoInvalidoException() {

        // Arrange
        String paterno = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        paterno,
                        "Lopez",
                        "carlos@escuela.com",
                        "1234567890"
                )
        );
    }

    @Test
    void crear_apellidoMaternoVacio_lanzaDatoInvalidoException() {

        // Arrange
        String materno = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        materno,
                        "carlos@escuela.com",
                        "1234567890"
                )
        );
    }

    @Test
    void crear_emailVacio_lanzaDatoInvalidoException() {

        // Arrange
        String email = "";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        "Lopez",
                        email,
                        "1234567890"
                )
        );
    }

    @Test
    void crear_emailMenorA8Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String email = "a@b.com";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        "Lopez",
                        email,
                        "1234567890"
                )
        );
    }

    @Test
    void crear_telefonoMenorA10Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String telefono = "123456789";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        "Lopez",
                        "carlos@escuela.com",
                        telefono
                )
        );
    }

    @Test
    void crear_telefonoMayorA10Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String telefono = "12345678901";

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        "Lopez",
                        "carlos@escuela.com",
                        telefono
                )
        );
    }

    @Test
    void crear_telefonoNulo_lanzaDatoInvalidoException() {

        // Arrange
        String telefono = null;

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> Maestro.crear(
                        "Carlos",
                        "Garcia",
                        "Lopez",
                        "carlos@escuela.com",
                        telefono
                )
        );
    }

    // =========================================
    // ACTUALIZAR
    // =========================================

    @Test
    void actualizar_datosValidos_actualizaMaestro() {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act
        maestro.actualizar(
                "  Juan  ",
                "  Martinez  ",
                "  Perez  ",
                "  JUAN@ESCUELA.COM  ",
                "0987654321"
        );

        // Assert
        assertEquals("Juan", maestro.getNombre());
        assertEquals("Martinez", maestro.getApellidoPaterno());
        assertEquals("Perez", maestro.getApellidoMaterno());
        assertEquals("juan@escuela.com", maestro.getEmail());
        assertEquals("0987654321", maestro.getTelefono());
    }

    @Test
    void actualizar_telefonoInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> maestro.actualizar(
                        "Juan",
                        "Martinez",
                        "Perez",
                        "juan@escuela.com",
                        "12345"
                )
        );

        assertEquals("Carlos", maestro.getNombre());
        assertEquals("1234567890", maestro.getTelefono());
    }

    @Test
    void actualizar_emailVacio_lanzaDatoInvalidoException() {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> maestro.actualizar(
                        "Juan",
                        "Martinez",
                        "Perez",
                        "",
                        "0987654321"
                )
        );

        assertEquals("carlos@escuela.com", maestro.getEmail());
    }

    @Test
    void actualizar_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> maestro.actualizar(
                        "",
                        "Martinez",
                        "Perez",
                        "juan@escuela.com",
                        "0987654321"
                )
        );

        assertEquals("Carlos", maestro.getNombre());
    }

    // =========================================
    // NOMBRE COMPLETO
    // =========================================

    @Test
    void obtenerNombreCompleto_datosValidos_retornaNombreCompleto() {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act
        String resultado = maestro.obtenerNombreCompleto();

        // Assert
        assertEquals("Carlos Garcia Lopez", resultado);
    }
}