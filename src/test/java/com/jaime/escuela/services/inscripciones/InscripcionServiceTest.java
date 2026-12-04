package com.jaime.escuela.services.inscripciones;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;
import com.jaime.escuela.dto.inscripciones.*;
import com.jaime.escuela.mappers.InscripcionMapper;
import com.jaime.escuela.repositories.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {
    @Mock private InscripcionRepository inscripcionRepository;
    @Mock private AlumnoRepository alumnoRepository;
    @Mock private GrupoRepository grupoRepository;
    @Mock private CalificacionRepository calificacionRepository;
    @Mock private InscripcionMapper inscripcionMapper;
    @InjectMocks private InscripcionServiceImpl inscripcionService;
    @Test
    void listar_conDatos() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        var response = new InscripcionMapper().entidadAResponse(e);
        when(inscripcionMapper.entidadAResponse(e)).thenReturn(response);
        when(inscripcionRepository.findAll()).thenReturn(List.of(e));
        assertEquals(List.of(response),inscripcionService.listar());
        verify(inscripcionRepository).findAll();
    }

    @Test
    void listar_vacio() {
        when(inscripcionRepository.findAll()).thenReturn(List.of());
        assertTrue(inscripcionService.listar().isEmpty()); verifyNoInteractions(inscripcionMapper);
    }

    @Test
    void obtener_existente() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(e));
        var response = new InscripcionMapper().entidadAResponse(e);
        when(inscripcionMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,inscripcionService.obtenerPorId(1L));
    }

    @Test
    void obtener_inexistente() {
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.obtenerPorId(99L));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_valido() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(alumnoRepository.findById(6L)).thenReturn(Optional.of(e.getAlumno()));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(inscripcionMapper.requestAEntidad(r,e.getAlumno(),e.getGrupo())).thenReturn(e);
        var response = new InscripcionMapper().entidadAResponse(e);
        when(inscripcionMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,inscripcionService.registrar(r)); verify(inscripcionRepository).saveAndFlush(e);
    }

    @Test
    void registrar_relacionInexistente() {
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(alumnoRepository.findById(6L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.registrar(r));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_conflicto() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(alumnoRepository.findById(6L)).thenReturn(Optional.of(e.getAlumno()));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(6L,2L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> inscripcionService.registrar(r));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_valido() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(e));
        when(alumnoRepository.findById(6L)).thenReturn(Optional.of(e.getAlumno()));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(inscripcionMapper.entidadAResponse(e)).thenAnswer(i -> new InscripcionMapper().entidadAResponse(e));
        var resultado = inscripcionService.actualizar(r,1L); assertNotNull(resultado);
        assertEquals(6L,e.getAlumno().getId()); assertEquals(2L,e.getGrupo().getId());
        verify(inscripcionRepository).saveAndFlush(e);
    }

    @Test
    void actualizar_conflicto() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(e));
        when(alumnoRepository.findById(6L)).thenReturn(Optional.of(e.getAlumno()));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(e.getGrupo()));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(6L,2L,1L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> inscripcionService.actualizar(r,1L));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_inexistente() {
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.actualizar(r,99L));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void eliminar_valido() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(e));
        inscripcionService.eliminar(1L); verify(inscripcionRepository).delete(e); verify(inscripcionRepository).flush();
    }

    @Test
    void eliminar_inexistente() {
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.eliminar(99L));
        verify(inscripcionRepository,never()).delete(any(Inscripcion.class));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void eliminar_conCalificacion() {
        Inscripcion e = Inscripcion.builder().id(1L).alumno(alumno()).grupo(grupo()).build();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(e));
        when(calificacionRepository.existsByInscripcionId(1L)).thenReturn(true);
        assertThrows(EntidadRelacionadaException.class, () -> inscripcionService.eliminar(1L));
        verify(inscripcionRepository,never()).delete(any(Inscripcion.class));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_grupoInexistente() {
        InscripcionRequest r = new InscripcionRequest(6L,2L);
        when(alumnoRepository.findById(6L)).thenReturn(Optional.of(alumno()));
        when(grupoRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.registrar(r));
        verify(inscripcionRepository,never()).saveAndFlush(any());
    }
}
