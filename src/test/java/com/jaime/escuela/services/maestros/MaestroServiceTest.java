package com.jaime.escuela.services.maestros;

import com.jaime.escuela.dto.maestros.MaestroRequest;
import com.jaime.escuela.dto.maestros.MaestroResponse;
import com.jaime.escuela.entities.Maestro;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.exceptions.RecursoNoEncontradoException;
import com.jaime.escuela.mappers.MaestroMapper;
import com.jaime.escuela.repositories.GrupoRepository;
import com.jaime.escuela.repositories.MaestroRepository;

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
class MaestroServiceTest {

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private MaestroMapper maestroMapper;

    @InjectMocks
    private MaestroServiceImpl maestroService;

    // METODOS AUXILIARES

    private Maestro crearMaestro() {
        return Maestro.builder()
                .id(1L)
                .nombre("Carlos")
                .apellidoPaterno("Garcia")
                .apellidoMaterno("Lopez")
                .email("carlos@escuela.com")
                .telefono("1234567890")
                .build();
    }

    private MaestroRequest crearRequest() {
        return new MaestroRequest(
                "Carlos",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );
    }

    private MaestroResponse crearResponse(Maestro maestro) {
        return new MaestroResponse(
                maestro.getId(),
                maestro.obtenerNombreCompleto(),
                maestro.getEmail(),
                maestro.getTelefono(),
                List.of()
        );
    }

    // LISTAR

    @Test
    void listar_conMaestros_retornaLista() {

        // Arrange
        Maestro maestro = crearMaestro();
        MaestroResponse response = crearResponse(maestro);

        when(maestroRepository.findAll())
                .thenReturn(List.of(maestro));

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(response);

        // Act
        var resultado = maestroService.listar();

        // Assert
        assertEquals(List.of(response), resultado);

        verify(maestroRepository).findAll();
        verify(maestroMapper).entidadAResponse(maestro);
    }

    @Test
    void listar_sinMaestros_retornaListaVacia() {

        // Arrange
        when(maestroRepository.findAll())
                .thenReturn(List.of());

        // Act
        var resultado = maestroService.listar();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(maestroRepository).findAll();
        verifyNoInteractions(maestroMapper);
    }

    @Test
    void listar_errorRepositorio_propagaExcepcion() {

        // Arrange
        when(maestroRepository.findAll())
                .thenThrow(new RuntimeException("Error BD"));

        // Act + Assert
        assertThrows(
                RuntimeException.class,
                () -> maestroService.listar()
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaMaestro() {

        // Arrange
        Maestro maestro = crearMaestro();
        MaestroResponse response = crearResponse(maestro);

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(response);

        // Act
        var resultado = maestroService.obtenerPorId(1L);

        // Assert
        assertEquals(response, resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Carlos Garcia Lopez", resultado.nombre());

        verify(maestroRepository).findById(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(maestroRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> maestroService.obtenerPorId(99L)
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(maestroMapper);
    }

    // REGISTRAR

    @Test
    void registrar_datosValidos_guardaMaestro() {

        // Arrange
        MaestroRequest request = crearRequest();
        Maestro maestro = crearMaestro();
        MaestroResponse response = crearResponse(maestro);

        when(maestroRepository.existsByEmailIgnoreCase(
                request.email()
        )).thenReturn(false);

        when(maestroRepository.existsByTelefono(
                request.telefono()
        )).thenReturn(false);

        when(maestroMapper.requestAEntidad(request))
                .thenReturn(maestro);

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(response);

        // Act
        var resultado = maestroService.registrar(request);

        // Assert
        assertEquals(response, resultado);

        verify(maestroRepository)
                .existsByEmailIgnoreCase(request.email());

        verify(maestroRepository)
                .existsByTelefono(request.telefono());

        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void registrar_emailDuplicado_lanzaConflictoException() {

        // Arrange
        MaestroRequest request = crearRequest();

        when(maestroRepository.existsByEmailIgnoreCase(
                request.email()
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> maestroService.registrar(request)
        );

        assertEquals(
                "Ya existe un maestro registrado con el email: "
                        + request.email(),
                error.getMessage()
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verify(maestroRepository, never())
                .existsByTelefono(anyString());

        verifyNoInteractions(maestroMapper);
    }

    @Test
    void registrar_telefonoDuplicado_lanzaConflictoException() {

        // Arrange
        MaestroRequest request = crearRequest();

        when(maestroRepository.existsByEmailIgnoreCase(
                request.email()
        )).thenReturn(false);

        when(maestroRepository.existsByTelefono(
                request.telefono()
        )).thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> maestroService.registrar(request)
        );

        assertEquals(
                "Ya existe un maestro registrado con el teléfono: "
                        + request.telefono(),
                error.getMessage()
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(maestroMapper);
    }

    @Test
    void registrar_datosInvalidos_lanzaDatoInvalidoException() {

        // Arrange
        MaestroRequest request = new MaestroRequest(
                "",
                "Garcia",
                "Lopez",
                "carlos@escuela.com",
                "1234567890"
        );

        when(maestroRepository.existsByEmailIgnoreCase(
                request.email()
        )).thenReturn(false);

        when(maestroRepository.existsByTelefono(
                request.telefono()
        )).thenReturn(false);

        when(maestroMapper.requestAEntidad(request))
                .thenAnswer(invocacion -> Maestro.crear(
                        request.nombre(),
                        request.apellidoPaterno(),
                        request.apellidoMaterno(),
                        request.email(),
                        request.telefono()
                ));

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> maestroService.registrar(request)
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaMaestro() {

        // Arrange
        Maestro maestro = crearMaestro();

        MaestroRequest request = new MaestroRequest(
                "Juan",
                "Martinez",
                "Perez",
                "juan@escuela.com",
                "0987654321"
        );

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), 1L
        )).thenReturn(false);

        when(maestroRepository.existsByTelefonoAndIdNot(
                request.telefono(), 1L
        )).thenReturn(false);

        when(maestroMapper.entidadAResponse(maestro))
                .thenAnswer(invocacion -> crearResponse(maestro));

        // Act
        var resultado = maestroService.actualizar(request, 1L);

        // Assert
        assertEquals("Juan", maestro.getNombre());
        assertEquals("Martinez", maestro.getApellidoPaterno());
        assertEquals("Perez", maestro.getApellidoMaterno());

        assertEquals("juan@escuela.com", resultado.email());
        assertEquals("0987654321", resultado.telefono());

        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void actualizar_emailDuplicado_lanzaConflictoException() {

        // Arrange
        Maestro maestro = crearMaestro();
        MaestroRequest request = crearRequest();

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), 1L
        )).thenReturn(true);

        // Act + Assert
        assertThrows(
                ConflictoException.class,
                () -> maestroService.actualizar(request, 1L)
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(maestroMapper);
    }

    @Test
    void actualizar_telefonoDuplicado_lanzaConflictoException() {

        // Arrange
        Maestro maestro = crearMaestro();
        MaestroRequest request = crearRequest();

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), 1L
        )).thenReturn(false);

        when(maestroRepository.existsByTelefonoAndIdNot(
                request.telefono(), 1L
        )).thenReturn(true);

        // Act + Assert
        assertThrows(
                ConflictoException.class,
                () -> maestroService.actualizar(request, 1L)
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        MaestroRequest request = crearRequest();

        when(maestroRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> maestroService.actualizar(request, 99L)
        );

        verify(maestroRepository, never())
                .saveAndFlush(any());
    }

    // ELIMINAR

    @Test
    void eliminar_sinGrupos_eliminaMaestro() {

        // Arrange
        Maestro maestro = crearMaestro();

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(grupoRepository.existsByMaestroId(1L))
                .thenReturn(false);

        // Act
        maestroService.eliminar(1L);

        // Assert
        verify(maestroRepository).delete(maestro);
        verify(maestroRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        Maestro maestro = crearMaestro();

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(grupoRepository.existsByMaestroId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException error = assertThrows(
                EntidadRelacionadaException.class,
                () -> maestroService.eliminar(1L)
        );

        assertEquals(
                "No se puede eliminar el maestro ya que tiene grupos asignados",
                error.getMessage()
        );

        verify(maestroRepository, never())
                .delete(any(Maestro.class));

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verify(maestroRepository, never()).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(maestroRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> maestroService.eliminar(99L)
        );

        verify(maestroRepository, never())
                .delete(any(Maestro.class));

        verify(maestroRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(grupoRepository);
    }
}