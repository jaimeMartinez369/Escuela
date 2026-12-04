package com.jaime.escuela.services.aulas;

import com.jaime.escuela.dto.aulas.AulaRequest;
import com.jaime.escuela.dto.aulas.AulaResponse;
import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.exceptions.RecursoNoEncontradoException;
import com.jaime.escuela.mappers.AulaMapper;
import com.jaime.escuela.repositories.AulaRepository;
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
class AulaServiceTest {

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private AulaMapper aulaMapper;

    @InjectMocks
    private AulaServiceImpl aulaService;

    // METODOS AUXILIARES

    private Aula crearAula() {
        return Aula.builder()
                .id(1L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();
    }

    private AulaRequest crearRequest() {
        return new AulaRequest("Aula 101", 30);
    }

    private AulaResponse crearResponse(Aula aula) {
        return new AulaResponse(
                aula.getId(),
                aula.getNombre(),
                aula.getCapacidad()
        );
    }

    // LISTAR

    @Test
    void listar_conAulas_retornaLista() {

        // Arrange
        Aula aula = crearAula();
        AulaResponse response = crearResponse(aula);

        when(aulaRepository.findAll())
                .thenReturn(List.of(aula));

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(response);

        // Act
        var resultado = aulaService.listar();

        // Assert
        assertEquals(List.of(response), resultado);

        verify(aulaRepository).findAll();
        verify(aulaMapper).entidadAResponse(aula);
    }

    @Test
    void listar_sinAulas_retornaListaVacia() {

        // Arrange
        when(aulaRepository.findAll())
                .thenReturn(List.of());

        // Act
        var resultado = aulaService.listar();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(aulaRepository).findAll();
        verifyNoInteractions(aulaMapper);
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaAula() {

        // Arrange
        Aula aula = crearAula();
        AulaResponse response = crearResponse(aula);

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(response);

        // Act
        var resultado = aulaService.obtenerPorId(1L);

        // Assert
        assertEquals(response, resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Aula 101", resultado.nombre());
        assertEquals(30, resultado.capacidad());

        verify(aulaRepository).findById(1L);
        verify(aulaMapper).entidadAResponse(aula);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> aulaService.obtenerPorId(99L)
        );

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(aulaMapper);
    }

    // REGISTRAR

    @Test
    void registrar_datosValidos_guardaAula() {

        // Arrange
        AulaRequest request = crearRequest();
        Aula aula = crearAula();
        AulaResponse response = crearResponse(aula);

        when(aulaRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(false);

        when(aulaMapper.requestAEntidad(request))
                .thenReturn(aula);

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(response);

        // Act
        var resultado = aulaService.registrar(request);

        // Assert
        assertEquals(response, resultado);

        verify(aulaRepository)
                .existsByNombreIgnoreCase(request.nombre());

        verify(aulaMapper).requestAEntidad(request);

        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        AulaRequest request = crearRequest();

        when(aulaRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> aulaService.registrar(request)
        );

        assertEquals(
                "Ya existe un aula registrada con el nombre: Aula 101",
                error.getMessage()
        );

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(aulaMapper);
    }

    @Test
    void registrar_capacidadInvalida_lanzaDatoInvalidoException() {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 101", 0
        );

        when(aulaRepository.existsByNombreIgnoreCase(
                request.nombre()
        )).thenReturn(false);

        when(aulaMapper.requestAEntidad(request))
                .thenAnswer(invocacion -> Aula.crear(
                        request.nombre(),
                        request.capacidad()
                ));

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> aulaService.registrar(request)
        );

        verify(aulaRepository, never())
                .saveAndFlush(any());
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaAula() {

        // Arrange
        Aula aula = crearAula();

        AulaRequest request = new AulaRequest(
                "Aula 202", 50
        );

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L
        )).thenReturn(false);

        when(aulaMapper.entidadAResponse(aula))
                .thenAnswer(invocacion -> crearResponse(aula));

        // Act
        var resultado = aulaService.actualizar(request, 1L);

        // Assert
        assertEquals("Aula 202", aula.getNombre());
        assertEquals(50, aula.getCapacidad());

        assertEquals("Aula 202", resultado.nombre());
        assertEquals(50, resultado.capacidad());

        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void actualizar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        Aula aula = crearAula();

        AulaRequest request = new AulaRequest(
                "Aula 202", 50
        );

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> aulaService.actualizar(request, 1L)
        );

        assertEquals(
                "Ya existe una aula registrada con el nombre: Aula 202",
                error.getMessage()
        );

        assertEquals("Aula 101", aula.getNombre());

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(aulaMapper);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        AulaRequest request = crearRequest();

        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> aulaService.actualizar(request, 99L)
        );

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(aulaMapper);
    }

    // ELIMINAR

    @Test
    void eliminar_sinGrupos_eliminaAula() {

        // Arrange
        Aula aula = crearAula();

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository.existsByAulaId(1L))
                .thenReturn(false);

        // Act
        aulaService.eliminar(1L);

        // Assert
        verify(aulaRepository).delete(aula);
        verify(aulaRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        Aula aula = crearAula();

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository.existsByAulaId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException error = assertThrows(
                EntidadRelacionadaException.class,
                () -> aulaService.eliminar(1L)
        );

        assertEquals(
                "No se puede eliminar el aula ya que tiene grupos asignados",
                error.getMessage()
        );

        verify(aulaRepository, never())
                .delete(any(Aula.class));

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verify(aulaRepository, never()).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> aulaService.eliminar(99L)
        );

        verify(aulaRepository, never())
                .delete(any(Aula.class));

        verify(aulaRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(grupoRepository);
    }
}
