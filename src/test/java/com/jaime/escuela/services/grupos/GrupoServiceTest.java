package com.jaime.escuela.services.grupos;

import com.jaime.escuela.dto.grupos.*;
import com.jaime.escuela.dto.datos.*;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.exceptions.*;
import com.jaime.escuela.mappers.GrupoMapper;
import com.jaime.escuela.repositories.*;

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
class GrupoServiceTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private GrupoMapper grupoMapper;

    @InjectMocks
    private GrupoServiceImpl grupoService;

    // METODOS AUXILIARES

    private Curso crearCurso() {
        return Curso.builder()
                .id(1L)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(8)
                .build();
    }

    private Maestro crearMaestro() {
        return Maestro.builder()
                .id(2L)
                .nombre("Carlos")
                .apellidoPaterno("Garcia")
                .apellidoMaterno("Lopez")
                .email("carlos@escuela.com")
                .telefono("1234567890")
                .build();
    }

    private Aula crearAula() {
        return Aula.builder()
                .id(3L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();
    }

    private Grupo crearGrupo() {
        return Grupo.builder()
                .id(4L)
                .curso(crearCurso())
                .maestro(crearMaestro())
                .aula(crearAula())
                .periodo("2026-01")
                .build();
    }

    private GrupoRequest crearRequest() {
        return new GrupoRequest(1L, 2L, 3L, "2026-01");
    }

    private GrupoResponse crearResponse(Grupo grupo) {

        return new GrupoResponse(
                grupo.getId(),
                new DatosCurso(
                        grupo.getCurso().getNombre(),
                        grupo.getCurso().getDescripcion(),
                        grupo.getCurso().getCreditos()
                ),
                new DatosMaestro(
                        grupo.getMaestro().obtenerNombreCompleto(),
                        grupo.getMaestro().getEmail(),
                        grupo.getMaestro().getTelefono()
                ),
                new DatosAula(
                        grupo.getAula().getNombre(),
                        grupo.getAula().getCapacidad()
                ),
                List.of(),
                grupo.getPeriodo()
        );
    }

    private void simularRelaciones(Grupo grupo) {

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(grupo.getCurso()));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(grupo.getMaestro()));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(grupo.getAula()));
    }

    // LISTAR

    @Test
    void listar_conGrupos_retornaLista() {
        // Arrange
        Grupo grupo = crearGrupo();
        GrupoResponse response = crearResponse(grupo);

        when(grupoRepository.findAll())
                .thenReturn(List.of(grupo));

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(response);

        // Act
        var resultado = grupoService.listar();

        // Assert
        assertEquals(List.of(response), resultado);
        verify(grupoRepository).findAll();
        verify(grupoMapper).entidadAResponse(grupo);
    }

    @Test
    void listar_sinGrupos_retornaListaVacia() {
        // Arrange
        when(grupoRepository.findAll())
                .thenReturn(List.of());

        // Act
        var resultado = grupoService.listar();

        // Assert
        assertTrue(resultado.isEmpty());
        verifyNoInteractions(grupoMapper);
    }

    // OBTENER POR ID

    @Test
    void obtenerPorId_idExistente_retornaGrupo() {
        // Arrange
        Grupo grupo = crearGrupo();
        GrupoResponse response = crearResponse(grupo);

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(response);

        // Act
        var resultado = grupoService.obtenerPorId(4L);

        // Assert
        assertEquals(response, resultado);
        assertEquals(4L, resultado.id());
        assertEquals("2026-01", resultado.periodo());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaExcepcion() {
        // Arrange
        when(grupoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.obtenerPorId(99L));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    // REGISTRAR

    @Test
    void registrar_datosValidos_guardaGrupo() {
        // Arrange
        Grupo grupo = crearGrupo();
        GrupoRequest request = crearRequest();
        GrupoResponse response = crearResponse(grupo);

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-01"))
                .thenReturn(false);

        when(grupoMapper.requestAEntidad(
                request, grupo.getCurso(),
                grupo.getMaestro(), grupo.getAula()))
                .thenReturn(grupo);

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(response);

        // Act
        var resultado = grupoService.registrar(request);

        // Assert
        assertEquals(response, resultado);
        verify(grupoRepository).saveAndFlush(grupo);
    }

    @Test
    void registrar_cursoInexistente_lanzaExcepcion() {
        // Arrange
        GrupoRequest request = crearRequest();

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.registrar(request));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroRepository, aulaRepository);
        verifyNoInteractions(grupoMapper);
    }

    @Test
    void registrar_maestroInexistente_lanzaExcepcion() {
        // Arrange
        GrupoRequest request = crearRequest();

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(crearCurso()));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.registrar(request));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaRepository);
        verifyNoInteractions(grupoMapper);
    }

    @Test
    void registrar_aulaInexistente_lanzaExcepcion() {
        // Arrange
        GrupoRequest request = crearRequest();

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(crearCurso()));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(crearMaestro()));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.registrar(request));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() {
        // Arrange
        Grupo grupo = crearGrupo();
        GrupoRequest request = crearRequest();

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-01"))
                .thenReturn(true);

        // Act + Assert
        ConflictoException error = assertThrows(
                ConflictoException.class,
                () -> grupoService.registrar(request));

        assertEquals(
                "Ya existe un grupo registrado con el mismo curso, maestro, aula y periodo",
                error.getMessage());

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    @Test
    void registrar_periodoInvalido_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = crearGrupo();

        GrupoRequest request =
                new GrupoRequest(1L, 2L, 3L, "2026-13");

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-13"))
                .thenReturn(false);

        when(grupoMapper.requestAEntidad(
                request, grupo.getCurso(),
                grupo.getMaestro(), grupo.getAula()))
                .thenAnswer(invocacion ->
                        Grupo.crear(request.periodo()));

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupoService.registrar(request));

        verify(grupoRepository, never()).saveAndFlush(any());
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaGrupo() {
        // Arrange
        Grupo grupo = crearGrupo();

        GrupoRequest request =
                new GrupoRequest(1L, 2L, 3L, "2026-02");

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-02", 4L))
                .thenReturn(false);

        when(grupoMapper.entidadAResponse(grupo))
                .thenAnswer(invocacion -> crearResponse(grupo));

        // Act
        var resultado = grupoService.actualizar(request, 4L);

        // Assert
        assertEquals("2026-02", grupo.getPeriodo());
        assertEquals("2026-02", resultado.periodo());

        verify(grupoRepository).saveAndFlush(grupo);
    }

    @Test
    void actualizar_combinacionDuplicada_lanzaConflictoException() {
        // Arrange
        Grupo grupo = crearGrupo();

        GrupoRequest request =
                new GrupoRequest(1L, 2L, 3L, "2026-02");

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-02", 4L))
                .thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class,
                () -> grupoService.actualizar(request, 4L));

        assertEquals("2026-01", grupo.getPeriodo());
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_idInexistente_lanzaExcepcion() {
        // Arrange
        GrupoRequest request = crearRequest();

        when(grupoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.actualizar(request, 99L));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(cursoRepository,
                maestroRepository, aulaRepository);
    }

    @Test
    void actualizar_periodoInvalido_lanzaExcepcion() {
        // Arrange
        Grupo grupo = crearGrupo();

        GrupoRequest request =
                new GrupoRequest(1L, 2L, 3L, "2026-15");

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        simularRelaciones(grupo);

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-15", 4L))
                .thenReturn(false);

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupoService.actualizar(request, 4L));

        assertEquals("2026-01", grupo.getPeriodo());
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    // ELIMINAR

    @Test
    void eliminar_sinRelaciones_eliminaGrupo() {
        // Arrange
        Grupo grupo = crearGrupo();

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(4L))
                .thenReturn(false);

        when(horarioRepository.existsByGrupoId(4L))
                .thenReturn(false);

        // Act
        grupoService.eliminar(4L);

        // Assert
        verify(grupoRepository).delete(grupo);
        verify(grupoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        Grupo grupo = crearGrupo();

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(4L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException error = assertThrows(
                EntidadRelacionadaException.class,
                () -> grupoService.eliminar(4L));

        assertEquals(
                "No se puede eliminar el grupo ya que tiene inscripciones asociadas",
                error.getMessage());

        verify(grupoRepository, never()).delete(any(Grupo.class));
        verify(grupoRepository, never()).saveAndFlush(any());
        verify(grupoRepository, never()).flush();
        verifyNoInteractions(horarioRepository);
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() {
        // Arrange
        Grupo grupo = crearGrupo();

        when(grupoRepository.findById(4L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(4L))
                .thenReturn(false);

        when(horarioRepository.existsByGrupoId(4L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException error = assertThrows(
                EntidadRelacionadaException.class,
                () -> grupoService.eliminar(4L));

        assertEquals(
                "No se puede eliminar el grupo ya que tiene horarios asociados",
                error.getMessage());

        verify(grupoRepository, never()).delete(any(Grupo.class));
        verify(grupoRepository, never()).saveAndFlush(any());
        verify(grupoRepository, never()).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaExcepcion() {
        // Arrange
        when(grupoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> grupoService.eliminar(99L));

        verify(grupoRepository, never()).delete(any(Grupo.class));
        verify(grupoRepository, never()).saveAndFlush(any());

        verifyNoInteractions(
                inscripcionRepository, horarioRepository);
    }
}