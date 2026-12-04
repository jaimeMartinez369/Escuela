package com.jaime.escuela.services.calificaciones;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.jaime.escuela.utils.TestFixtures.*;
import com.jaime.escuela.dto.calificaciones.*;
import com.jaime.escuela.mappers.CalificacionMapper;
import com.jaime.escuela.repositories.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {
    @Mock private CalificacionRepository calificacionRepository;
    @Mock private InscripcionRepository inscripcionRepository;
    @Mock private CalificacionMapper calificacionMapper;
    @InjectMocks private CalificacionServiceImpl calificacionService;
    @Test
    void listar_conDatos() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        var response = new CalificacionMapper().entidadAResponse(e);
        when(calificacionMapper.entidadAResponse(e)).thenReturn(response);
        when(calificacionRepository.findAll()).thenReturn(List.of(e));
        assertEquals(List.of(response),calificacionService.listar());
        verify(calificacionRepository).findAll();
    }

    @Test
    void listar_vacio() {
        when(calificacionRepository.findAll()).thenReturn(List.of());
        assertTrue(calificacionService.listar().isEmpty()); verifyNoInteractions(calificacionMapper);
    }

    @Test
    void obtener_existente() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(e));
        var response = new CalificacionMapper().entidadAResponse(e);
        when(calificacionMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,calificacionService.obtenerPorId(1L));
    }

    @Test
    void obtener_inexistente() {
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.obtenerPorId(99L));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_valido() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("8.00"));
        when(inscripcionRepository.findById(7L)).thenReturn(Optional.of(e.getInscripcion()));
        when(calificacionMapper.requestAEntidad(r,e.getInscripcion())).thenReturn(e);
        var response = new CalificacionMapper().entidadAResponse(e);
        when(calificacionMapper.entidadAResponse(e)).thenReturn(response);
        assertEquals(response,calificacionService.registrar(r)); verify(calificacionRepository).saveAndFlush(e);
    }

    @Test
    void registrar_relacionInexistente() {
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("8.00"));
        when(inscripcionRepository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.registrar(r));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void registrar_conflicto() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("8.00"));
        when(inscripcionRepository.findById(7L)).thenReturn(Optional.of(e.getInscripcion()));
        when(calificacionRepository.existsByInscripcionId(7L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> calificacionService.registrar(r));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_valido() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("9.00"));
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(e));
        when(inscripcionRepository.findById(7L)).thenReturn(Optional.of(e.getInscripcion()));
        when(calificacionMapper.entidadAResponse(e)).thenAnswer(i -> new CalificacionMapper().entidadAResponse(e));
        var resultado = calificacionService.actualizar(r,1L); assertNotNull(resultado);
        assertEquals(new BigDecimal("9.00"),e.getCalificacion()); assertSame(e,e.getInscripcion().getCalificacion());
        verify(calificacionRepository).saveAndFlush(e);
    }

    @Test
    void actualizar_conflicto() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("9.00"));
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(e));
        when(inscripcionRepository.findById(7L)).thenReturn(Optional.of(e.getInscripcion()));
        when(calificacionRepository.existsByInscripcionIdAndIdNot(7L,1L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> calificacionService.actualizar(r,1L));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_inexistente() {
        CalificacionRequest r = new CalificacionRequest(7L,new BigDecimal("9.00"));
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.actualizar(r,99L));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void eliminar_valido() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(e));
        calificacionService.eliminar(1L); verify(calificacionRepository).delete(e); verify(calificacionRepository).flush(); assertNull(e.getInscripcion().getCalificacion());
    }

    @Test
    void eliminar_inexistente() {
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.eliminar(99L));
        verify(calificacionRepository,never()).delete(any(Calificacion.class));
        verify(calificacionRepository,never()).saveAndFlush(any());
    }

    @Test
    void actualizar_cambiaInscripcion() {
        Calificacion e = Calificacion.builder().id(1L).inscripcion(inscripcion()).calificacion(new BigDecimal("8.00")).build();
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(e));
        Inscripcion anterior = e.getInscripcion(); anterior.asignarDatosCalificacion(e);
        Inscripcion nueva = Inscripcion.builder().id(8L).alumno(alumno()).grupo(grupo()).build();
        when(inscripcionRepository.findById(8L)).thenReturn(Optional.of(nueva));
        when(calificacionMapper.entidadAResponse(e)).thenAnswer(i -> new CalificacionMapper().entidadAResponse(e));
        calificacionService.actualizar(new CalificacionRequest(8L,BigDecimal.TEN),1L);
        assertNull(anterior.getCalificacion()); assertSame(e,nueva.getCalificacion()); assertSame(nueva,e.getInscripcion()); verify(calificacionRepository).saveAndFlush(e);
    }
}
