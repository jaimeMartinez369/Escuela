package com.jaime.escuela.controllers;

import com.jaime.escuela.entities.Alumno;
import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.entities.Calificacion;
import com.jaime.escuela.entities.Curso;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Inscripcion;
import com.jaime.escuela.entities.Maestro;
import com.jaime.escuela.repositories.AlumnoRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AlumnoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String URL = "/api/alumnos";

    // =========================================
    // METODOS AUXILIARES
    // =========================================

    private Alumno crearAlumno() {

        Alumno alumno = Alumno.crear(
                "Pedro",
                "Garcia",
                "Lopez"
        );

        alumno.asignarDatosAcademicos(
                "pedro@escuela.com",
                "1234567890"
        );

        return alumnoRepository.saveAndFlush(alumno);
    }

    private Grupo crearGrupo(
            String nombreCurso,
            String telefono) {

        Curso curso = Curso.crear(
                nombreCurso,
                "Curso de prueba",
                8
        );

        Maestro maestro = Maestro.crear(
                "Carlos",
                "Garcia",
                "Perez",
                nombreCurso.toLowerCase() + "@escuela.com",
                telefono
        );

        Aula aula = Aula.crear(
                "Aula " + nombreCurso,
                30
        );

        entityManager.persist(curso);
        entityManager.persist(maestro);
        entityManager.persist(aula);

        Grupo grupo = Grupo.crear("2026-01");

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        entityManager.persist(grupo);
        entityManager.flush();

        return grupo;
    }

    private Inscripcion crearInscripcion(
            Alumno alumno,
            Grupo grupo) {

        Inscripcion inscripcion = Inscripcion.crear();

        inscripcion.asignarDatosAlumno(alumno);
        inscripcion.asignarDatosGrupo(grupo);

        entityManager.persist(inscripcion);

        alumno.getInscripciones().add(inscripcion);

        entityManager.flush();

        return inscripcion;
    }

    private void crearCalificacion(
            Inscripcion inscripcion,
            BigDecimal nota) {

        Calificacion calificacion =
                Calificacion.crear(nota);

        calificacion.asignarDatosInscripcion(inscripcion);

        entityManager.persist(calificacion);

        inscripcion.asignarDatosCalificacion(calificacion);

        entityManager.flush();
    }

    // =========================================
    // PRUEBA 1 - REGISTRAR CORRECTAMENTE
    // =========================================

    @Test
    void registrar_datosValidos_generaMatriculaYEmail()
            throws Exception {

        // Arrange
        String json = """
                {
                    "nombre": "Juan",
                    "apellidoPaterno": "Martinez",
                    "apellidoMaterno": "Perez"
                }
                """;

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").isNotEmpty())
                .andExpect(jsonPath("$.matricula").isNotEmpty());
    }

    // =========================================
    // PRUEBA 2 - REGISTRAR CON NOMBRE VACIO
    // =========================================

    @Test
    void registrar_nombreVacio_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        String json = """
                {
                    "nombre": "",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Lopez"
                }
                """;

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.errores").isNotEmpty());
    }

    // =========================================
    // PRUEBA 3 - LISTAR ALUMNOS
    // =========================================

    @Test
    void listar_conAlumnos_retornaLista()
            throws Exception {

        // Arrange
        crearAlumno();

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre")
                        .value("Pedro Garcia Lopez"));
    }

    // =========================================
    // PRUEBA 4 - ALUMNO SIN CALIFICACIONES
    // =========================================

    @Test
    void obtenerPorId_sinCalificaciones_retornaPromedioCero()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", alumno.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Pedro Garcia Lopez"))
                .andExpect(jsonPath("$.promedio").value(0.0))
                .andExpect(jsonPath("$.calificaciones").isEmpty());
    }

    // =========================================
    // PRUEBA 5 - ALUMNO INEXISTENTE
    // =========================================

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        Long id = 999999L;

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Alumno no encontrado con id: " + id));
    }

    // =========================================
    // PRUEBA 6 - ID CERO
    // =========================================

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.errores[0]")
                        .value("El ID debe ser positivo"));
    }

    // =========================================
    // PRUEBA 7 - ID NEGATIVO
    // =========================================

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.errores[0]")
                        .value("El ID debe ser positivo"));
    }

    // =========================================
    // PRUEBA 8 - ACTUALIZAR ID INEXISTENTE
    // =========================================

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        Long id = 999999L;

        String json = """
                {
                    "nombre": "Juan",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Lopez"
                }
                """;

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Alumno no encontrado con id: " + id));
    }

    // =========================================
    // PRUEBA 9 - ELIMINAR SIN INSCRIPCIONES
    // =========================================

    @Test
    void eliminar_sinInscripciones_eliminaAlumno()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        // Act
        mockMvc.perform(delete(URL + "/{id}", alumno.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // Assert
        entityManager.flush();
        entityManager.clear();

        assertFalse(
                alumnoRepository.existsById(alumno.getId())
        );
    }

    // =========================================
    // PRUEBA 10 - PROMEDIO CON CALIFICACIONES
    // =========================================

    @Test
    void obtenerPorId_conCalificaciones_retornaPromedio()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        Grupo grupo1 = crearGrupo(
                "Java", "1234567890"
        );

        Grupo grupo2 = crearGrupo(
                "SQL", "0987654321"
        );

        Inscripcion inscripcion1 =
                crearInscripcion(alumno, grupo1);

        Inscripcion inscripcion2 =
                crearInscripcion(alumno, grupo2);

        crearCalificacion(
                inscripcion1, new BigDecimal("8.00")
        );

        crearCalificacion(
                inscripcion2, new BigDecimal("10.00")
        );

        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", alumno.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio")
                        .value(9.0))
                .andExpect(jsonPath("$.calificaciones.length()")
                        .value(2));
    }

    // =========================================
    // PRUEBA 11 - CALIFICACIONES NULAS
    // =========================================

    @Test
    void obtenerPorId_conCalificacionesNulas_ignoraNulos()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        Grupo grupo1 = crearGrupo(
                "Java", "1234567890"
        );

        Grupo grupo2 = crearGrupo(
                "SQL", "0987654321"
        );

        Inscripcion inscripcion1 =
                crearInscripcion(alumno, grupo1);

        crearInscripcion(alumno, grupo2);

        crearCalificacion(
                inscripcion1, new BigDecimal("9.00")
        );

        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", alumno.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio")
                        .value(9.0))
                .andExpect(jsonPath("$.calificaciones.length()")
                        .value(2));
    }

    // =========================================
    // PRUEBA 12 - ACTUALIZAR NOMBRE
    // =========================================

    @Test
    void actualizar_cambiaNombre_regeneraMatriculaYEmail()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        String emailAnterior = alumno.getEmail();
        String matriculaAnterior = alumno.getMatricula();

        String json = """
                {
                    "nombre": "Juan",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Lopez"
                }
                """;

        // Act
        mockMvc.perform(put(URL + "/{id}", alumno.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email").isNotEmpty())
                .andExpect(jsonPath("$.matricula").isNotEmpty());

        entityManager.flush();
        entityManager.clear();

        Alumno actualizado = alumnoRepository
                .findById(alumno.getId())
                .orElseThrow();

        // Assert
        assertEquals("Juan", actualizado.getNombre());

        assertNotEquals(
                emailAnterior,
                actualizado.getEmail()
        );

        assertNotEquals(
                matriculaAnterior,
                actualizado.getMatricula()
        );

        assertEquals(
                10,
                actualizado.getMatricula().length()
        );
    }

    // =========================================
    // PRUEBA 13 - CAMBIAR APELLIDO MATERNO
    // =========================================

    @Test
    void actualizar_cambiaApellidoMaterno_regeneraMatriculaYEmail()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        String emailAnterior = alumno.getEmail();
        String matriculaAnterior = alumno.getMatricula();

        String json = """
                {
                    "nombre": "Pedro",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Perez"
                }
                """;

        // Act
        mockMvc.perform(put(URL + "/{id}", alumno.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Pedro Garcia Perez"));

        entityManager.flush();
        entityManager.clear();

        Alumno actualizado = alumnoRepository
                .findById(alumno.getId())
                .orElseThrow();

        // Assert
        assertEquals(
                "Perez",
                actualizado.getApellidoMaterno()
        );

        assertNotEquals(
                emailAnterior,
                actualizado.getEmail()
        );

        assertNotEquals(
                matriculaAnterior,
                actualizado.getMatricula()
        );
    }

    // =========================================
    // PRUEBA 14 - ACTUALIZAR SIN CAMBIOS
    // =========================================

    @Test
    void actualizar_mismosDatos_conservaMatriculaYEmail()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        String emailAnterior = alumno.getEmail();
        String matriculaAnterior = alumno.getMatricula();

        String json = """
                {
                    "nombre": "Pedro",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Lopez"
                }
                """;

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", alumno.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email")
                        .value(emailAnterior))
                .andExpect(jsonPath("$.matricula")
                        .value(matriculaAnterior));
    }

    // =========================================
    // PRUEBA 15 - ELIMINAR CON INSCRIPCIONES
    // =========================================

    @Test
    void eliminar_conInscripciones_retorna409()
            throws Exception {

        // Arrange
        Alumno alumno = crearAlumno();

        Grupo grupo = crearGrupo(
                "Java", "1234567890"
        );

        crearInscripcion(alumno, grupo);

        // Act
        mockMvc.perform(delete(URL + "/{id}", alumno.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el alumno ya que tiene inscripciones asignadas"
                ));

        // Assert
        assertTrue(
                alumnoRepository.existsById(alumno.getId())
        );
    }

    // =========================================
    // PRUEBA 16 - ELIMINAR ID INEXISTENTE
    // =========================================

    @Test
    void eliminar_idInexistente_retorna404()
            throws Exception {

        // Arrange
        Long id = 999999L;

        // Act + Assert
        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Alumno no encontrado con id: " + id
                ));
    }
}