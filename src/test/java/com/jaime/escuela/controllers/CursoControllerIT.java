package com.jaime.escuela.controllers;

import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.entities.Curso;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Maestro;
import com.jaime.escuela.repositories.CursoRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CursoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String URL = "/api/cursos";

    // METODOS AUXILIARES

    private Curso crearCurso() {
        return cursoRepository.saveAndFlush(
                Curso.crear("Java", "Curso de Java", 8)
        );
    }

    private Curso crearSegundoCurso() {
        return cursoRepository.saveAndFlush(
                Curso.crear("SQL", "Curso de SQL", 6)
        );
    }

    private String crearJson(
            String nombre,
            String descripcion,
            Integer creditos) {

        return """
                {
                    "nombre": "%s",
                    "descripcion": "%s",
                    "creditos": %s
                }
                """.formatted(nombre, descripcion, creditos);
    }

    private Grupo crearGrupo(Curso curso) {

        Maestro maestro = Maestro.crear(
                "Carlos",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );

        Aula aula = Aula.crear("Aula 101", 30);

        entityManager.persist(maestro);
        entityManager.persist(aula);

        Grupo grupo = Grupo.crear("2026-01");

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        entityManager.persist(grupo);

        curso.getGrupos().add(grupo);

        entityManager.flush();

        return grupo;
    }

    // LISTAR

    @Test
    void listar_conCursos_retornaLista()
            throws Exception {

        // Arrange
        crearCurso();

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre")
                        .value("Java"))
                .andExpect(jsonPath("$[0].descripcion")
                        .value("Curso de Java"))
                .andExpect(jsonPath("$[0].creditos")
                        .value(8));
    }

    @Test
    void listar_sinCursos_retornaListaVacia()
            throws Exception {

        // Arrange
        // Base de pruebas sin registros.

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaCurso()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", curso.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(curso.getId()))
                .andExpect(jsonPath("$.nombre")
                        .value("Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Curso de Java"))
                .andExpect(jsonPath("$.creditos")
                        .value(8));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404()
            throws Exception {

        // Arrange
        Long id = 999999L;

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: " + id));
    }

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

    // REGISTRAR

    @Test
    void registrar_datosValidos_retorna201()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java", "Curso de Java", 8
        );

        // Act
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre")
                        .value("Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Curso de Java"))
                .andExpect(jsonPath("$.creditos")
                        .value(8));

        // Assert
        assertTrue(
                cursoRepository.existsByNombreIgnoreCase("Java")
        );
    }

    @Test
    void registrar_nombreVacio_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "", "Curso de Java", 8
        );

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_nombreMayorA100Caracteres_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "A".repeat(101),
                "Descripcion",
                8
        );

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

    @Test
    void registrar_descripcionMayorA200Caracteres_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java",
                "A".repeat(201),
                8
        );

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

    @Test
    void registrar_descripcionNula_retorna201()
            throws Exception {

        // Arrange
        String json = """
                {
                    "nombre": "Java",
                    "descripcion": null,
                    "creditos": 8
                }
                """;

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre")
                        .value("Java"))
                .andExpect(jsonPath("$.creditos")
                        .value(8))
                .andExpect(jsonPath("$.descripcion").isEmpty());

        entityManager.flush();
        entityManager.clear();

        Curso curso = cursoRepository.findAll().get(0);

        assertNull(curso.getDescripcion());
    }

    @Test
    void registrar_creditosCero_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java", "Descripcion", 0
        );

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

    @Test
    void registrar_creditosNegativos_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java", "Descripcion", -5
        );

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

    @Test
    void registrar_creditosNulos_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java", "Descripcion", null
        );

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

    @Test
    void registrar_creditosMayorA99_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Java", "Descripcion", 100
        );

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

    @Test
    void registrar_nombreDuplicado_retorna409()
            throws Exception {

        // Arrange
        crearCurso();

        String json = crearJson(
                "JAVA", "Otro curso", 6
        );

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un curso registrado con el nombre: JAVA"
                ));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_retorna200()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();

        String json = crearJson(
                "Spring Boot",
                "Curso de Spring Boot",
                10
        );

        // Act
        mockMvc.perform(put(URL + "/{id}", curso.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Spring Boot"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Curso de Spring Boot"))
                .andExpect(jsonPath("$.creditos")
                        .value(10));

        entityManager.flush();
        entityManager.clear();

        Curso actualizado = cursoRepository
                .findById(curso.getId())
                .orElseThrow();

        // Assert
        assertEquals("Spring Boot", actualizado.getNombre());
        assertEquals("Curso de Spring Boot",
                actualizado.getDescripcion());
        assertEquals(10, actualizado.getCreditos());
    }

    @Test
    void actualizar_mismoNombre_retorna200()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();

        String json = crearJson(
                "Java", "Descripcion actualizada", 10
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", curso.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Descripcion actualizada"))
                .andExpect(jsonPath("$.creditos")
                        .value(10));
    }

    @Test
    void actualizar_nombreDeOtroCurso_retorna409()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();
        Curso segundo = crearSegundoCurso();

        String json = crearJson(
                segundo.getNombre(),
                "Descripcion",
                8
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", curso.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un curso registrado con el nombre: SQL"
                ));
    }

    @Test
    void actualizar_idInexistente_retorna404()
            throws Exception {

        // Arrange
        Long id = 999999L;

        String json = crearJson(
                "Java", "Curso de Java", 8
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: " + id));
    }

    // ELIMINAR

    @Test
    void eliminar_sinGrupos_retorna204()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();

        // Act
        mockMvc.perform(delete(URL + "/{id}", curso.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();

        // Assert
        assertFalse(
                cursoRepository.existsById(curso.getId())
        );
    }

    @Test
    void eliminar_conGrupos_retorna409()
            throws Exception {

        // Arrange
        Curso curso = crearCurso();

        crearGrupo(curso);

        // Act
        mockMvc.perform(delete(URL + "/{id}", curso.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el curso ya que tiene grupos asignados"
                ));

        // Assert
        assertTrue(
                cursoRepository.existsById(curso.getId())
        );
    }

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
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: " + id));
    }
}
