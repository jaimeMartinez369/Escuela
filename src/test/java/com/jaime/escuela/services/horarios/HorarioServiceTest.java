package com.jaime.escuela.services.horarios;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;
import com.jaime.escuela.dto.horarios.*;
import com.jaime.escuela.mappers.HorarioMapper;
import com.jaime.escuela.repositories.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class HorarioServiceTest {
    @Mock private HorarioRepository horarioRepository;
    @Mock private GrupoRepository grupoRepository;
    @Mock private HorarioMapper horarioMapper;
    @InjectMocks private HorarioServiceImpl horarioService;
    @Test
    void listar_conDatos() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        var response = new HorarioMapper().entidadAResponse(e);
        when(horarioMapper.entidadAResponse(e)).thenReturn(response);
        when(horarioRepository.findAll()).thenReturn(List.of(e));
        assertEquals(List.of(response),horarioService.listar());
        verify(horarioRepository).findAll();
    }

    @Test
    void listar_vacio() {
        when(horarioRepository.findAll()).thenReturn(List.of());
        assertTrue(horarioService.listar().isEmpty()); verifyNoInteractions(horarioMapper);
    }

    @Test
    void obtener_existente() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(e));
        var response = new HorarioMapper().entidadAResponse(e);
        when(horarioMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,horarioService.obtenerPorId(1L));
    }

    @Test
    void obtener_inexistente() {
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.obtenerPorId(99L));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_valido() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Lunes","08:00","10:00");
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioMapper.requestAEntidad(r,e.getGrupo())).thenReturn(e);
        var response = new HorarioMapper().entidadAResponse(e);
        when(horarioMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,horarioService.registrar(r)); verify(horarioRepository).saveAndFlush(e);
    }

    @Test
    void registrar_relacionInexistente() {
        HorarioRequest r = new HorarioRequest(2L,"Lunes","08:00","10:00");
        when(grupoRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.registrar(r));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_conflicto() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Lunes","08:00","10:00");
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioMapper.requestAEntidad(r,e.getGrupo())).thenReturn(e);
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(2L,DiaSemana.LUNES,"10:00","08:00")).thenReturn(true);
        assertThrows(ConflictoException.class, () -> horarioService.registrar(r));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_valido() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Martes","10:00","11:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(e));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioMapper.entidadAResponse(e)).thenAnswer(i -> new HorarioMapper().entidadAResponse(e));
        var resultado = horarioService.actualizar(r,1L); assertNotNull(resultado);
        assertEquals("Martes 10:00 - 11:00",e.obtenerHorario());
        verify(horarioRepository).saveAndFlush(e);
    }

    @Test
    void actualizar_conflicto() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Martes","10:00","11:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(e));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(2L,DiaSemana.MARTES,"11:00","10:00",1L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> horarioService.actualizar(r,1L));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_inexistente() {
        HorarioRequest r = new HorarioRequest(2L,"Martes","10:00","11:00");
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.actualizar(r,99L));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void eliminar_valido() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(e));
        horarioService.eliminar(1L); verify(horarioRepository).delete(e); verify(horarioRepository).flush();
    }

    @Test
    void eliminar_inexistente() {
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.eliminar(99L));
        verify(horarioRepository,never()).delete(any(Horario.class));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_traslapeAula() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Lunes","08:00","10:00");
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioMapper.requestAEntidad(r,e.getGrupo())).thenReturn(e);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(5L,"2026-01",DiaSemana.LUNES,"10:00","08:00")).thenReturn(true);
        assertThrows(ConflictoException.class, () -> horarioService.registrar(r));
        verify(horarioRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_traslapeAula() {
        Horario e = Horario.builder().id(1L).grupo(grupo()).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        HorarioRequest r = new HorarioRequest(2L,"Martes","10:00","11:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(e));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(5L,"2026-01",DiaSemana.MARTES,"11:00","10:00",1L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> horarioService.actualizar(r,1L));
        verify(horarioRepository,never()).saveAndFlush(any());
    }
}
