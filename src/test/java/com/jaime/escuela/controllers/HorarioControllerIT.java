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
import com.jaime.escuela.repositories.HorarioRepository;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class HorarioControllerIT {
    @Autowired private MockMvc mockMvc;
    @Autowired private EntityManager em;
    @Autowired private HorarioRepository horarioRepository;
    private static final String URL = "/api/horarios";
    private String json(Long g,String dia,String inicio,String fin) { return "{\"idGrupo\":"+g+",\"dia\":\""+dia+"\",\"horaInicio\":\""+inicio+"\",\"horaFin\":\""+fin+"\"}"; }
    @Test
    void listar_vacio() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void listar_conDatos() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        em.clear();
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$[0].horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void obtener_existente() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        em.clear();
        mockMvc.perform(get(URL+"/{id}",e.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void obtener_inexistente() throws Exception {
        mockMvc.perform(get(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 999999"));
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
        Grupo g = grupoDb(em);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","08:00","10:00"))).andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
        assertEquals(1L,horarioRepository.count());
    }

    @Test
    void registrar_relacionInexistente() throws Exception {
        Grupo g = grupoDb(em);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(999999L,"Lunes","08:00","10:00"))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Grupo no encontrado con id: 999999"));
    }

    @Test
    void registrar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","25:00","26:00"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void registrar_conflicto() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","08:00","10:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario ya asignado al mismo grupo"));
    }

    @Test
    void actualizar_valido() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Martes","10:00","11:00"))).andExpect(status().isOk()).andExpect(jsonPath("$.horario").value("Martes 10:00 - 11:00"));
    }

    @Test
    void actualizar_inexistente() throws Exception {
        Grupo g = grupoDb(em);
        mockMvc.perform(put(URL+"/{id}",999999L).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Martes","10:00","11:00"))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 999999"));
    }

    @Test
    void actualizar_datosInvalidos() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","25:00","26:00"))).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").exists()).andExpect(jsonPath("$.errores").isNotEmpty());
    }

    @Test
    void eliminar_valido() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(delete(URL+"/{id}",e.getId())).andExpect(status().isNoContent()).andExpect(content().string(""));
        em.flush(); em.clear(); assertFalse(horarioRepository.existsById(e.getId()));
    }

    @Test
    void eliminar_inexistente() throws Exception {
        mockMvc.perform(delete(URL+"/{id}",999999L)).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 999999"));
    }

    @Test
    void registrar_traslapeParcial() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","09:00","11:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario ya asignado al mismo grupo"));
    }

    @Test
    void registrar_contenido() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","08:30","09:30"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario ya asignado al mismo grupo"));
    }

    @Test
    void registrar_contiene() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","07:00","11:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario ya asignado al mismo grupo"));
    }

    @Test
    void registrar_adyacente() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","10:00","11:00"))).andExpect(status().isCreated());
    }

    @Test
    void registrar_otroDia() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Martes","08:00","10:00"))).andExpect(status().isCreated());
    }

    @Test
    void registrar_mismaAulaOtroGrupo() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        Grupo otro = otroGrupoDb(em,g,"2026-01");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(otro.getId(),"Lunes","09:00","11:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario en la misma aula durante el periodo 2026-01"));
    }

    @Test
    void registrar_mismaAulaOtroPeriodo() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        Grupo otro = otroGrupoDb(em,g,"2026-02");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(otro.getId(),"Lunes","09:00","11:00"))).andExpect(status().isCreated());
    }

    @Test
    void registrar_horasIguales() throws Exception {
        Grupo g = grupoDb(em);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","08:00","08:00"))).andExpect(status().is(400)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("La hora de fin debe ser posterior a la hora de inicio"));
    }

    @Test
    void registrar_diaDesconocido() throws Exception {
        Grupo g = grupoDb(em);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Domingo","08:00","10:00"))).andExpect(status().is(404)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("No existe un día de la semana con la descripción: Domingo"));
    }

    @Test
    void actualizar_mismoHorario() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","08:00","10:00"))).andExpect(status().isOk());
    }

    @Test
    void actualizar_traslapeGrupo() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        Horario otro = horarioDb(em,g,DiaSemana.LUNES,"11:00","12:00");
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","11:30","13:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario ya asignado al mismo grupo"));
    }

    @Test
    void actualizar_traslapeAula() throws Exception {
        Grupo g = grupoDb(em);
        Horario e = horarioDb(em,g,DiaSemana.LUNES,"08:00","10:00");
        Grupo otro = otroGrupoDb(em,g,"2026-01"); horarioDb(em,otro,DiaSemana.LUNES,"11:00","12:00");
        mockMvc.perform(put(URL+"/{id}",e.getId()).contentType(MediaType.APPLICATION_JSON).content(json(g.getId(),"Lunes","11:30","13:00"))).andExpect(status().is(409)).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("El horario se traslapa con otro horario en la misma aula durante el periodo 2026-01"));
    }
}
