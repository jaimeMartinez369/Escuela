package com.jaime.escuela.controllers;

import com.jaime.escuela.entities.*;
import com.jaime.escuela.repositories.GrupoRepository;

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
class GrupoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String URL = "/api/grupos";

    // METODOS AUXILIARES

    private Grupo prepararGrupo(String periodo) {

        Curso curso = Curso.crear(
                "Java", "Curso de Java", 8
        );

        Maestro maestro = Maestro.crear(
                "Carlos", "Garcia", "Lopez",
                "carlos@escuela.com", "1234567890"
        );

        Aula aula = Aula.crear("Aula 101", 30);

        entityManager.persist(curso);
        entityManager.persist(maestro);
        entityManager.persist(aula);
        entityManager.flush();

        Grupo grupo = Grupo.crear(periodo);

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        return grupo;
    }

    private Grupo crearGrupo() {
        return grupoRepository.saveAndFlush(
                prepararGrupo("2026-01")
        );
    }

    private Grupo crearSegundoGrupo(Grupo primero) {

        Grupo segundo = Grupo.crear("2026-02");

        segundo.asignarCurso(primero.getCurso());
        segundo.asignarMaestro(primero.getMaestro());
        segundo.asignarAula(primero.getAula());

        return grupoRepository.saveAndFlush(segundo);
    }

    private String crearJson(
            Long idCurso,
            Long idMaestro,
            Long idAula,
            String periodo) {

        return """
                {
                    "idCurso": %s,
                    "idMaestro": %s,
                    "idAula": %s,
                    "periodo": "%s"
                }
                """.formatted(
                idCurso, idMaestro, idAula, periodo
        );
    }

    private String crearJson(Grupo grupo, String periodo) {

        return crearJson(
                grupo.getCurso().getId(),
                grupo.getMaestro().getId(),
                grupo.getAula().getId(),
                periodo
        );
    }

    private void crearInscripcion(Grupo grupo) {

        Alumno alumno = Alumno.crear(
                "Pedro", "Garcia", "Lopez"
        );

        alumno.asignarDatosAcademicos(
                "pedro@escuela.com", "1234567890"
        );

        entityManager.persist(alumno);

        Inscripcion inscripcion = Inscripcion.crear();

        inscripcion.asignarDatosAlumno(alumno);
        inscripcion.asignarDatosGrupo(grupo);

        entityManager.persist(inscripcion);
        entityManager.flush();
    }

    // LISTAR

    @Test
    void listar_conGrupos_retornaLista() throws Exception {
        // Arrange
        crearGrupo();

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$[0].curso.nombre")
                        .value("Java"));
    }

    @Test
    void listar_sinGrupos_retornaListaVacia() throws Exception {
        // Arrange
        // Base de pruebas vacia.

        // Act + Assert
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaGrupo() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", grupo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(grupo.getId()))
                .andExpect(jsonPath("$.curso.nombre").value("Java"))
                .andExpect(jsonPath("$.curso.creditos").value(8))
                .andExpect(jsonPath("$.maestro").exists())
                .andExpect(jsonPath("$.maestro.email")
                        .value("carlos@escuela.com"))
                .andExpect(jsonPath("$.aula").exists())
                .andExpect(jsonPath("$.aula.capacidad").value(30))
                .andExpect(jsonPath("$.horarios").isEmpty())
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404() throws Exception {
        // Arrange
        Long id = 999999L;

        // Act + Assert
        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Grupo no encontrado con id: " + id));
    }

    @Test
    void obtenerPorId_idCero_retorna400() throws Exception {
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
    void obtenerPorId_idNegativo_retorna400() throws Exception {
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
    void registrar_datosValidos_retorna201() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(grupo, "2026-01");

        // Act
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.curso.nombre").value("Java"))
                .andExpect(jsonPath("$.maestro").exists())
                .andExpect(jsonPath("$.aula").exists())
                .andExpect(jsonPath("$.periodo").value("2026-01"));

        // Assert
        assertTrue(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        grupo.getCurso().getId(),
                        grupo.getMaestro().getId(),
                        grupo.getAula().getId(),
                        "2026-01"));
    }

    @Test
    void registrar_cursoInexistente_retorna404() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(
                999999L,
                grupo.getMaestro().getId(),
                grupo.getAula().getId(),
                "2026-01");

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: 999999"));
    }

    @Test
    void registrar_maestroInexistente_retorna404() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(
                grupo.getCurso().getId(),
                999999L,
                grupo.getAula().getId(),
                "2026-01");

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Maestro no encontrado con id: 999999"));
    }

    @Test
    void registrar_aulaInexistente_retorna404() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(
                grupo.getCurso().getId(),
                grupo.getMaestro().getId(),
                999999L,
                "2026-01");

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Aula no encontrado con id: 999999"));
    }

    @Test
    void registrar_periodoInvalido_retorna400() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(grupo, "2026-13");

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
    void registrar_periodoVacio_retorna400() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(grupo, "");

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
    void registrar_idCursoNulo_retorna400() throws Exception {
        // Arrange
        String json = crearJson(null, 2L, 3L, "2026-01");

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
    void registrar_idMaestroNegativo_retorna400() throws Exception {
        // Arrange
        String json = crearJson(1L, -2L, 3L, "2026-01");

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
    void registrar_idAulaCero_retorna400() throws Exception {
        // Arrange
        String json = crearJson(1L, 2L, 0L, "2026-01");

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
    void registrar_combinacionDuplicada_retorna409() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        String json = crearJson(grupo, "2026-01");

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un grupo registrado con el mismo curso, maestro, aula y periodo"
                ));
    }

    @Test
    void registrar_mismasRelacionesOtroPeriodo_retorna201()
            throws Exception {

        // Arrange
        Grupo grupo = crearGrupo();

        String json = crearJson(grupo, "2026-02");

        // Act + Assert
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.periodo").value("2026-02"));

        assertEquals(2L, grupoRepository.count());
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_retorna200() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        String json = crearJson(grupo, "2026-03");

        // Act
        mockMvc.perform(put(URL + "/{id}", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2026-03"));

        entityManager.flush();
        entityManager.clear();

        Grupo actualizado = grupoRepository
                .findById(grupo.getId()).orElseThrow();

        // Assert
        assertEquals("2026-03", actualizado.getPeriodo());
    }

    @Test
    void actualizar_mismaCombinacion_retorna200() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        String json = crearJson(grupo, "2026-01");

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void actualizar_combinacionDuplicada_retorna409() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        Grupo segundo = crearSegundoGrupo(grupo);

        String json = crearJson(grupo, segundo.getPeriodo());

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "Ya existe un grupo registrado con el mismo curso, maestro, aula y periodo"
                ));
    }

    @Test
    void actualizar_idInexistente_retorna404() throws Exception {
        // Arrange
        Grupo grupo = prepararGrupo("2026-01");

        String json = crearJson(grupo, "2026-01");

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Grupo no encontrado con id: 999999"));
    }

    @Test
    void actualizar_periodoInvalido_retorna400() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        String json = crearJson(grupo, "2026-00");

        // Act + Assert
        mockMvc.perform(put(URL + "/{id}", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.errores").isNotEmpty());
    }

    // ELIMINAR

    @Test
    void eliminar_sinRelaciones_retorna204() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        // Act
        mockMvc.perform(delete(URL + "/{id}", grupo.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();

        // Assert
        assertFalse(grupoRepository.existsById(grupo.getId()));
    }

    @Test
    void eliminar_conInscripciones_retorna409() throws Exception {
        // Arrange
        Grupo grupo = crearGrupo();

        crearInscripcion(grupo);

        // Act
        mockMvc.perform(delete(URL + "/{id}", grupo.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el grupo ya que tiene inscripciones asociadas"
                ));

        // Assert
        assertTrue(grupoRepository.existsById(grupo.getId()));
    }

    @Test
    void eliminar_idInexistente_retorna404() throws Exception {
        // Arrange
        Long id = 999999L;

        // Act + Assert
        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Grupo no encontrado con id: " + id));
    }

    @Test
    void eliminar_conHorarios_retorna409() throws Exception {
        Grupo grupo = crearGrupo();
        com.jaime.escuela.utils.TestFixtures.horarioDb(entityManager, grupo,
                com.jaime.escuela.enums.DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(delete(URL+"/{id}",grupo.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No se puede eliminar el grupo ya que tiene horarios asociados"));
        assertTrue(grupoRepository.existsById(grupo.getId()));
    }
    @Test
    void obtenerPorId_conHorarios_retornaHorario() throws Exception {
        Grupo grupo = crearGrupo();
        com.jaime.escuela.utils.TestFixtures.horarioDb(entityManager, grupo,
                com.jaime.escuela.enums.DiaSemana.LUNES,"08:00","10:00");
        entityManager.clear();
        mockMvc.perform(get(URL+"/{id}",grupo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios[0]").value("Lunes 08:00 - 10:00"));
    }
}
