package com.jaime.escuela.controllers;

import com.jaime.escuela.entities.Maestro;
import com.jaime.escuela.entities.Curso;
import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.repositories.MaestroRepository;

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
class MaestroControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MaestroRepository maestroRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String URL = "/api/maestros";

    // METODOS AUXILIARES

    private Maestro crearMaestro() {

        Maestro maestro = Maestro.crear(
                "Carlos",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );

        return maestroRepository.saveAndFlush(maestro);
    }

    private Maestro crearSegundoMaestro() {

        Maestro maestro = Maestro.crear(
                "Laura",
                "Martinez",
                "Perez",
                "laura@escuela.com",
                "0987654321"
        );

        return maestroRepository.saveAndFlush(maestro);
    }

    private String crearJson(
            String nombre,
            String email,
            String telefono) {

        return """
                {
                    "nombre": "%s",
                    "apellidoPaterno": "Garcia",
                    "apellidoMaterno": "Lopez",
                    "email": "%s",
                    "telefono": "%s"
                }
                """.formatted(nombre, email, telefono);
    }

    private Grupo crearGrupo(Maestro maestro) {

        Curso curso = Curso.crear(
                "Programacion Java",
                "Curso de prueba",
                8
        );

        Aula aula = Aula.crear(
                "Aula 101",
                30
        );

        entityManager.persist(curso);
        entityManager.persist(aula);

        Grupo grupo = Grupo.crear("2026-01");

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        entityManager.persist(grupo);

        maestro.getGrupos().add(grupo);

        entityManager.flush();

        return grupo;
    }

    // =========================================
    // LISTAR
    // =========================================

    @Test
    void listar_conMaestros_retornaLista()
            throws Exception {

        // Arrange
        crearMaestro();

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre")
                        .value("Carlos Garcia Lopez"));
    }

    @Test
    void listar_sinMaestros_retornaListaVacia()
            throws Exception {

        // Arrange
        // La base de pruebas inicia sin registros.

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // =========================================
    // OBTENER POR ID
    // =========================================

    @Test
    void obtenerPorId_idExistente_retornaMaestro()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", maestro.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(maestro.getId()))
                .andExpect(jsonPath("$.nombre")
                        .value("Carlos Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("carlos@escuela.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("1234567890"))
                .andExpect(jsonPath("$.cursos").isEmpty());
    }

    @Test
    void obtenerPorId_conGrupos_retornaCursos()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        crearGrupo(maestro);

        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", maestro.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cursos").isArray())
                .andExpect(jsonPath("$.cursos.length()").value(1));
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
                        .value("Maestro no encontrado con id: " + id));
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

    // =========================================
    // REGISTRAR
    // =========================================

    @Test
    void registrar_datosValidos_retorna201()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Carlos",
                "CARLOS@ESCUELA.COM",
                "1234567890"
        );

        // Act
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre")
                        .value("Carlos Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("carlos@escuela.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("1234567890"));

        // Assert
        assertTrue(
                maestroRepository.existsByEmailIgnoreCase(
                        "carlos@escuela.com"
                )
        );
    }

    @Test
    void registrar_nombreVacio_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "",
                "carlos@escuela.com",
                "1234567890"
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
    void registrar_emailInvalido_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Carlos",
                "correo-invalido",
                "1234567890"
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
    void registrar_telefonoInvalido_retorna400()
            throws Exception {

        // Arrange
        String json = crearJson(
                "Carlos",
                "carlos@escuela.com",
                "ABC1234567"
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
    void registrar_emailDuplicadoIgnorandoMayusculas_retorna409()
            throws Exception {

        // Arrange
        crearMaestro();

        String json = crearJson(
                "Juan",
                "CARLOS@ESCUELA.COM",
                "0987654321"
        );

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un maestro registrado con el email: CARLOS@ESCUELA.COM"
                ));
    }

    @Test
    void registrar_telefonoDuplicado_retorna409()
            throws Exception {

        // Arrange
        crearMaestro();

        String json = crearJson(
                "Juan",
                "juan@escuela.com",
                "1234567890"
        );

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un maestro registrado con el teléfono: 1234567890"
                ));
    }

    // =========================================
    // ACTUALIZAR
    // =========================================

    @Test
    void actualizar_datosValidos_retorna200()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        String json = crearJson(
                "Juan",
                "JUAN@ESCUELA.COM",
                "0987654321"
        );

        // Act
        mockMvc.perform(put(URL + "/{id}", maestro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("juan@escuela.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("0987654321"));

        entityManager.flush();
        entityManager.clear();

        Maestro actualizado = maestroRepository
                .findById(maestro.getId())
                .orElseThrow();

        // Assert
        assertEquals("Juan", actualizado.getNombre());
        assertEquals("juan@escuela.com", actualizado.getEmail());
        assertEquals("0987654321", actualizado.getTelefono());
    }

    @Test
    void actualizar_mismoEmailYTelefono_retorna200()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        String json = crearJson(
                "Juan",
                maestro.getEmail(),
                maestro.getTelefono()
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", maestro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("carlos@escuela.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("1234567890"));
    }

    @Test
    void actualizar_emailDeOtroMaestro_retorna409()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();
        Maestro segundo = crearSegundoMaestro();

        String json = crearJson(
                "Carlos",
                segundo.getEmail(),
                maestro.getTelefono()
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", maestro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un maestro registrado con el email: "
                                + segundo.getEmail()
                ));
    }

    @Test
    void actualizar_telefonoDeOtroMaestro_retorna409()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();
        Maestro segundo = crearSegundoMaestro();

        String json = crearJson(
                "Carlos",
                maestro.getEmail(),
                segundo.getTelefono()
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", maestro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un maestro registrado con el teléfono: "
                                + segundo.getTelefono()
                ));
    }

    @Test
    void actualizar_idInexistente_retorna404()
            throws Exception {

        // Arrange
        Long id = 999999L;

        String json = crearJson(
                "Carlos",
                "carlos@escuela.com",
                "1234567890"
        );

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Maestro no encontrado con id: " + id
                ));
    }

    // =========================================
    // ELIMINAR
    // =========================================

    @Test
    void eliminar_sinGrupos_retorna204()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        // Act
        mockMvc.perform(delete(URL + "/{id}", maestro.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();

        // Assert
        assertFalse(
                maestroRepository.existsById(maestro.getId())
        );
    }

    @Test
    void eliminar_conGrupos_retorna409()
            throws Exception {

        // Arrange
        Maestro maestro = crearMaestro();

        crearGrupo(maestro);

        // Act
        mockMvc.perform(delete(URL + "/{id}", maestro.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el maestro ya que tiene grupos asignados"
                ));

        // Assert
        assertTrue(
                maestroRepository.existsById(maestro.getId())
        );
    }
}
