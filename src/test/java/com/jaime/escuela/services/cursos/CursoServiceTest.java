package com.jaime.escuela.services.cursos;

import com.jaime.escuela.dto.cursos.CursoRequest;
import com.jaime.escuela.dto.cursos.CursoResponse;
import com.jaime.escuela.entities.Curso;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.exceptions.RecursoNoEncontradoException;
import com.jaime.escuela.mappers.CursoMapper;
import com.jaime.escuela.repositories.CursoRepository;
import com.jaime.escuela.repositories.GrupoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoMapper cursoMapper;

    @InjectMocks
    private CursoServiceImpl cursoService;

    // METODOS AUXILIARES

    private Curso crearCurso() {
        return Curso.builder()
                .id(1L)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(8)
                .build();
    }

    private CursoRequest crearRequest() {
        return new CursoRequest(
                "Java",
                "Curso de Java",
                8
        );
    }

    private CursoResponse crearResponse(Curso curso) {
        return new CursoResponse(
                curso.getId(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCreditos()
        );
    }

    // LISTAR

    @Test
    void listar_conCursos_retornaLista() {

        // Arrange
        Curso curso = crearCurso();
        CursoResponse response = crearResponse(curso);

        when(cursoRepository.findAll())
                .thenReturn(List.of(curso));

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(response);

        // Act
        var resultado = cursoService.listar();

        // Assert
        assertEquals(List.of(response), resultado);

        verify(cursoRepository).findAll();
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void listar_sinCursos_retornaListaVacia() {

        // Arrange
        when(cursoRepository.findAll())
                .thenReturn(List.of());

        // Act
        var resultado = cursoService.listar();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(cursoRepository).findAll();
        verifyNoInteractions(cursoMapper);
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaCurso() {

        // Arrange
        Curso curso = crearCurso();
        CursoResponse response = crearResponse(curso);

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(response);

        // Act
        var resultado = cursoService.obtenerPorId(1L);

        // Assert
        assertEquals(response, resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Java", resultado.nombre());
        assertEquals("Curso de Java", resultado.descripcion());
        assertEquals(8, resultado.creditos());

        verify(cursoRepository).findById(1L);
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(cursoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> cursoService.obtenerPorId(99L)
        );

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(cursoMapper);
    }

    // REGISTRAR

    @Test
    void registrar_datosValidos_guardaCurso() {

        // Arrange
        CursoRequest request = crearRequest();
        Curso curso = crearCurso();
        CursoResponse response = crearResponse(curso);

        when(cursoRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(false);

        when(cursoMapper.requestAEntidad(request))
                .thenReturn(curso);

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(response);

        // Act
        var resultado = cursoService.registrar(request);

        // Assert
        assertEquals(response, resultado);

        verify(cursoRepository)
                .existsByNombreIgnoreCase(request.nombre());

        verify(cursoMapper).requestAEntidad(request);
        verify(cursoRepository).saveAndFlush(curso);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        CursoRequest request = crearRequest();

        when(cursoRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> cursoService.registrar(request)
        );

        assertEquals(
                "Ya existe un curso registrado con el nombre: Java",
                error.getMessage()
        );

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(cursoMapper);
    }

    @Test
    void registrar_creditosInvalidos_lanzaDatoInvalidoException() {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Java", "Curso de Java", 0
        );

        when(cursoRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(false);

        when(cursoMapper.requestAEntidad(request))
                .thenAnswer(invocacion -> Curso.crear(
                        request.nombre(),
                        request.descripcion(),
                        request.creditos()
                ));

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> cursoService.registrar(request)
        );

        verify(cursoRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void registrar_descripcionInvalida_lanzaDatoInvalidoException() {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Java", "A".repeat(201), 8
        );

        when(cursoRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(false);

        when(cursoMapper.requestAEntidad(request))
                .thenAnswer(invocacion -> Curso.crear(
                        request.nombre(),
                        request.descripcion(),
                        request.creditos()
                ));

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> cursoService.registrar(request)
        );

        verify(cursoRepository, never())
                .saveAndFlush(any());
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCurso() {

        // Arrange
        Curso curso = crearCurso();

        CursoRequest request = new CursoRequest(
                "SQL", "Curso de SQL", 6
        );

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L
        )).thenReturn(false);

        when(cursoMapper.entidadAResponse(curso))
                .thenAnswer(invocacion -> crearResponse(curso));

        // Act
        var resultado = cursoService.actualizar(request, 1L);

        // Assert
        assertEquals("SQL", curso.getNombre());
        assertEquals("Curso de SQL", curso.getDescripcion());
        assertEquals(6, curso.getCreditos());

        assertEquals("SQL", resultado.nombre());
        assertEquals("Curso de SQL", resultado.descripcion());
        assertEquals(6, resultado.creditos());

        verify(cursoRepository).saveAndFlush(curso);
    }

    @Test
    void actualizar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        Curso curso = crearCurso();

        CursoRequest request = new CursoRequest(
                "SQL", "Curso de SQL", 6
        );

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> cursoService.actualizar(request, 1L)
        );

        assertEquals(
                "Ya existe un curso registrado con el nombre: SQL",
                error.getMessage()
        );

        assertEquals("Java", curso.getNombre());

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(cursoMapper);
    }

    @Test
    void actualizar_creditosInvalidos_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();

        CursoRequest request = new CursoRequest(
                "SQL", "Curso de SQL", -1
        );

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L
        )).thenReturn(false);

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> cursoService.actualizar(request, 1L)
        );

        assertEquals("Java", curso.getNombre());
        assertEquals(8, curso.getCreditos());

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(cursoMapper);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        CursoRequest request = crearRequest();

        when(cursoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> cursoService.actualizar(request, 99L)
        );

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(cursoMapper);
    }

    // ELIMINAR

    @Test
    void eliminar_sinGrupos_eliminaCurso() {

        // Arrange
        Curso curso = crearCurso();

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(grupoRepository.existsByCursoId(1L))
                .thenReturn(false);

        // Act
        cursoService.eliminar(1L);

        // Assert
        verify(cursoRepository).delete(curso);
        verify(cursoRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        Curso curso = crearCurso();

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(grupoRepository.existsByCursoId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException error = assertThrows(
                EntidadRelacionadaException.class,
                () -> cursoService.eliminar(1L)
        );

        assertEquals(
                "No se puede eliminar el curso ya que tiene grupos asignados",
                error.getMessage()
        );

        verify(cursoRepository, never())
                .delete(any(Curso.class));

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verify(cursoRepository, never()).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(cursoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> cursoService.eliminar(99L)
        );

        verify(cursoRepository, never())
                .delete(any(Curso.class));

        verify(cursoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(grupoRepository);
    }
}