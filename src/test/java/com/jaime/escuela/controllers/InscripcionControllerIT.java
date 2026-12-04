package com.jaime.escuela.controllers;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.jaime.escuela.repositories.InscripcionRepository;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InscripcionControllerIT {
    @Autowired private MockMvc mockMvc;
    @Autowired private EntityManager em;
    @Autowired private InscripcionRepository inscripcionRepository;
    private static final String URL = "/api/inscripciones";
    private String json(Long a,Long g) { return "{\"idAlumno\":"+a+",\"idGrupo\":"+g+"}"; }
    @Test
    void listar_vacio() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void listar_conDatos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        em.clear();
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$[0].grupo.curso").value("Java"));
    }

    @Test
    void obtener_existente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        em.clear();
        mockMvc.perform(get(URL+"/{id}",e.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.grupo.curso").value("Java"));
    }

    @Test
    void obtener_inexistente() throws Exception {
        mockMvc.perform(get(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 999999"));
    }

    @Test
    void obtener_idCero() throws Exception {
        mockMvc.perform(get(URL+"/{id}",0L)).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void obtener_idNegativo() throws Exception {
        mockMvc.perform(get(URL+"/{id}",-1L)).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_valido() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),g.getId()))).andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.grupo.curso").value("Java"));
        assertEquals(1L,inscripcionRepository.count());
    }

    @Test
    void registrar_relacionInexistente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(999999L,g.getId()))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Alumno no encontrado con id: 999999"));
    }

    @Test
    void registrar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(0L,g.getId()))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_conflicto() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),g.getId()))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El alumno ya se encuentra inscrito en este grupo"));
    }

    @Test
    void actualizar_valido() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),g.getId()))).andExpect(status().isOk()).andExpect(jsonPath("$.grupo.curso").value("Java"));
    }

    @Test
    void actualizar_inexistente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        mockMvc.perform(put(URL+"/{id}",999999L).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),g.getId()))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 999999"));
    }

    @Test
    void actualizar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(0L,g.getId()))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void eliminar_valido() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        mockMvc.perform(delete(URL+"/{id}",e.getId())).andExpect(status().isNoContent()).andExpect(content().string(""));
        em.flush(); em.clear(); assertFalse(inscripcionRepository.existsById(e.getId()));
    }

    @Test
    void eliminar_inexistente() throws Exception {
        mockMvc.perform(delete(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 999999"));
    }

    @Test
    void registrar_grupoInexistente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),999999L))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Grupo no encontrado con id: 999999"));
    }

    @Test
    void actualizar_duplicado() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        Grupo otro = otroGrupoDb(em,g,"2026-02"); inscripcionDb(em,a,otro);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(a.getId(),otro.getId()))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El alumno ya se encuentra inscrito en este grupo"));
    }

    @Test
    void eliminar_conCalificacion() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        calificacionDb(em,e);
        mockMvc.perform(delete(URL+"/{id}",e.getId())).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("No se puede eliminar la inscripción ya que tiene una calificación asociada"));
    }

    @Test
    void obtener_conCalificacion() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890");
        Inscripcion e = inscripcionDb(em,a,g);
        calificacionDb(em,e); em.clear();
        mockMvc.perform(get(URL+"/{id}",e.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.calificacion").value(8.0));
    }
}
