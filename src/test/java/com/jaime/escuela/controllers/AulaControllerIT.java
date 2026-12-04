package com.jaime.escuela.controllers;

import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.entities.Curso;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Maestro;
import com.jaime.escuela.repositories.AulaRepository;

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
class AulaControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AulaRepository aulaRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String URL = "/api/aulas";

    // METODOS AUXILIARES

    private Aula crearAula() {
        return aulaRepository.saveAndFlush(
                Aula.crear("Aula 101", 30)
        );
    }

    private Aula crearSegundaAula() {
        return aulaRepository.saveAndFlush(
                Aula.crear("Aula 202", 50)
        );
    }

    private String crearJson(
            String nombre,
            Integer capacidad) {

        return """
                {
                    "nombre": "%s",
                    "capacidad": %s
                }
                """.formatted(nombre, capacidad);
    }

    private Grupo crearGrupo(Aula aula) {

        Curso curso = Curso.crear(
                "Programacion Java",
                "Curso de prueba",
                8
        );

        Maestro maestro = Maestro.crear(
                "Carlos",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );

        entityManager.persist(curso);
        entityManager.persist(maestro);

        Grupo grupo = Grupo.crear("2026-01");

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        entityManager.persist(grupo);

        aula.getGrupos().add(grupo);

        entityManager.flush();

        return grupo;
    }

    // LISTAR

    @Test
    void listar_conAulas_retornaLista()
            throws Exception {

        // Arrange
        crearAula();

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre")
                        .value("Aula 101"))
                .andExpect(jsonPath("$[0].capacidad")
                        .value(30));
    }

    @Test
    void listar_sinAulas_retornaListaVacia()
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
    void obtenerPorId_idExistente_retornaAula()
            throws Exception {

        // Arrange
        Aula aula = crearAula();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", aula.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(aula.getId()))
                .andExpect(jsonPath("$.nombre")
                        .value("Aula 101"))
                .andExpect(jsonPath("$.capacidad")
                        .value(30));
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
                        .value("Aula no encontrado con id: " + id));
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

    // REGISTRAR

    @Test
    void registrar_datosValidos_retorna201()
            throws Exception {

        // Arrange
        String json = crearJson("Aula 101", 30);

        // Act
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre")
                        .value("Aula 101"))
                .andExpect(jsonPath("$.capacidad")
                        .value(30));

        // Assert
        assertTrue(
                aulaRepository.existsByNombreIgnoreCase(
                        "Aula 101"
                )
        );
    }

    @Test
    void registrar_nombreMenorA2Caracteres_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson("A", 30);

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "El nombre debe tener entre 2 y 30 caracteres"
                ));
    }

    @Test
    void registrar_capacidadCero_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson("Aula 101", 0);

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Los datos enviados no son válidos."
                ))
                .andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_capacidadNula_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson("Aula 101", null);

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
        crearAula();

        String json = crearJson("AULA 101", 50);

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un aula registrada con el nombre: AULA 101"
                ));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_retorna200()
            throws Exception {

        // Arrange
        Aula aula = crearAula();

        String json = crearJson("Aula 101", 50);

        // Act
        mockMvc.perform(put(URL + "/{id}", aula.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Aula 101"))
                .andExpect(jsonPath("$.capacidad")
                        .value(50));

        entityManager.flush();
        entityManager.clear();

        Aula actualizada = aulaRepository
                .findById(aula.getId())
                .orElseThrow();

        // Assert
        assertEquals("Aula 101", actualizada.getNombre());
        assertEquals(50, actualizada.getCapacidad());
    }

    @Test
    void actualizar_nombreDeOtraAula_retorna409()
            throws Exception {

        // Arrange
        Aula aula = crearAula();
        Aula segunda = crearSegundaAula();

        String json = crearJson(
                segunda.getNombre(), 40
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", aula.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe una aula registrada con el nombre: Aula 202"
                ));
    }

    @Test
    void actualizar_idInexistente_retorna404()
            throws Exception {

        // Arrange
        Long id = 999999L;

        String json = crearJson("Aula 202", 50);

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Aula no encontrado con id: " + id
                ));
    }

    // ELIMINAR

    @Test
    void eliminar_sinGrupos_retorna204()
            throws Exception {

        // Arrange
        Aula aula = crearAula();

        // Act
        mockMvc.perform(delete(URL + "/{id}", aula.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();

        // Assert
        assertFalse(
                aulaRepository.existsById(aula.getId())
        );
    }

    @Test
    void eliminar_conGrupos_retorna409()
            throws Exception {

        // Arrange
        Aula aula = crearAula();

        crearGrupo(aula);

        // Act
        mockMvc.perform(delete(URL + "/{id}", aula.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el aula ya que tiene grupos asignados"
                ));

        // Assert
        assertTrue(
                aulaRepository.existsById(aula.getId())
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
                .andExpect(jsonPath("$.detail").value(
                        "Aula no encontrado con id: " + id
                ));
    }
}
