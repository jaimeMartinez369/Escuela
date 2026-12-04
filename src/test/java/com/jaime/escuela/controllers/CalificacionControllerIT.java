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
import com.jaime.escuela.repositories.CalificacionRepository;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CalificacionControllerIT {
    @Autowired private MockMvc mockMvc;
    @Autowired private EntityManager em;
    @Autowired private CalificacionRepository calificacionRepository;
    private static final String URL = "/api/calificaciones";
    private String json(Long i,String nota) { return "{\"idInscripcion\":"+i+",\"calificacion\":"+nota+"}"; }
    @Test
    void listar_vacio() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void listar_conDatos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        em.clear();
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$[0].calificacion").value(8.0));
    }

    @Test
    void obtener_existente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        em.clear();
        mockMvc.perform(get(URL+"/{id}",e.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.calificacion").value(8.0));
    }

    @Test
    void obtener_inexistente() throws Exception {
        mockMvc.perform(get(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 999999"));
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
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"8.00"))).andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.calificacion").value(8.0));
        assertEquals(1L,calificacionRepository.count());
    }

    @Test
    void registrar_relacionInexistente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(999999L,"8.00"))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 999999"));
    }

    @Test
    void registrar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"11"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_conflicto() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"8.00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("La inscripción ya tiene una calificación registrada"));
    }

    @Test
    void actualizar_valido() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"9.00"))).andExpect(status().isOk()).andExpect(jsonPath("$.calificacion").value(9.0));
    }

    @Test
    void actualizar_inexistente() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(put(URL+"/{id}",999999L).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"9.00"))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 999999"));
    }

    @Test
    void actualizar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"11"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void eliminar_valido() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        mockMvc.perform(delete(URL+"/{id}",e.getId())).andExpect(status().isNoContent()).andExpect(content().string(""));
        em.flush(); em.clear(); assertFalse(calificacionRepository.existsById(e.getId()));
    }

    @Test
    void eliminar_inexistente() throws Exception {
        mockMvc.perform(delete(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 999999"));
    }

    @Test
    void registrar_notaCero() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"0"))).andExpect(status().isCreated()).andExpect(jsonPath("$.calificacion").value(0.0));
    }

    @Test
    void registrar_notaDiez() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"10"))).andExpect(status().isCreated()).andExpect(jsonPath("$.calificacion").value(10.0));
    }

    @Test
    void registrar_notaNegativa() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"-1"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_notaNula() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(i.getId(),"null"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void actualizar_inscripcionOcupada() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        Alumno otro = alumnoDb(em,"Juan","0987654321"); Inscripcion segunda = inscripcionDb(em,otro,g); calificacionDb(em,segunda);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(segunda.getId(),"9"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("La inscripción ya tiene una calificación registrada"));
    }

    @Test
    void actualizar_cambiaInscripcion() throws Exception {
        Grupo g = grupoDb(em); Alumno a = alumnoDb(em,"Pedro","1234567890"); Inscripcion i = inscripcionDb(em,a,g);
        Calificacion e = calificacionDb(em,i);
        Alumno otro = alumnoDb(em,"Juan","0987654321"); Inscripcion segunda = inscripcionDb(em,otro,g);
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(segunda.getId(),"9"))).andExpect(status().isOk());
        em.flush(); em.clear(); assertNull(em.find(Inscripcion.class,i.getId()).getCalificacion()); assertNotNull(em.find(Inscripcion.class,segunda.getId()).getCalificacion());
    }
}
