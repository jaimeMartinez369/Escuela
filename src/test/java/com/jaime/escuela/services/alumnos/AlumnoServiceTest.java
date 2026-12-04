package com.jaime.escuela.services.alumnos;

import com.jaime.escuela.dto.alumnos.AlumnoRequest;
import com.jaime.escuela.dto.alumnos.AlumnoResponse;
import com.jaime.escuela.dto.datos.DatosCalificacion;
import com.jaime.escuela.entities.Alumno;
import com.jaime.escuela.entities.Calificacion;
import com.jaime.escuela.entities.Inscripcion;
import com.jaime.escuela.exceptions.DatoInvalidoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.exceptions.RecursoNoEncontradoException;
import com.jaime.escuela.mappers.AlumnoMapper;
import com.jaime.escuela.repositories.AlumnoRepository;
import com.jaime.escuela.repositories.InscripcionRepository;
import com.jaime.escuela.utils.StringCustomUtils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private AlumnoMapper alumnoMapper;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @InjectMocks
    private AlumnoServiceImpl alumnoService;

    // =========================================
    // METODOS AUXILIARES
    // =========================================

    private Alumno crearAlumno() {

        Alumno alumno = Alumno.builder()
                .id(1L)
                .nombre("Pedro")
                .apellidoPaterno("Garcia")
                .apellidoMaterno("Lopez")
                .build();

        alumno.asignarDatosAcademicos(
                "pedro@escuela.com",
                "1234567890"
        );

        return alumno;
    }

    private AlumnoRequest crearRequest() {

        return new AlumnoRequest(
                "Pedro",
                "Garcia",
                "Lopez"
        );
    }

    private AlumnoResponse crearResponse(
            Alumno alumno,
            List<DatosCalificacion> calificaciones) {

        return new AlumnoResponse(
                alumno.getId(),
                alumno.obtenerNombreCompleto(),
                alumno.getEmail(),
                alumno.getMatricula(),
                StringCustomUtils.localDateAString(
                        alumno.getFechaIngreso()
                ),
                calificaciones,
                alumno.calcularPromedio()
        );
    }

    private void agregarCalificacion(
            Alumno alumno,
            BigDecimal valor) {

        Inscripcion inscripcion = Inscripcion.crear();

        inscripcion.asignarDatosAlumno(alumno);

        inscripcion.asignarDatosCalificacion(
                Calificacion.crear(valor)
        );

        alumno.getInscripciones().add(inscripcion);
    }

    // =========================================
    // REGISTRAR
    // =========================================

    @Test
    void registrar_datosValidos_generaMatriculaYEmail() {

        // Arrange
        AlumnoRequest request = crearRequest();

        Alumno alumno = crearAlumno();

        AlumnoResponse response = crearResponse(
                alumno, List.of()
        );

        when(alumnoRepository.generarEmail(
                "Pedro", "Garcia", "Lopez"
        )).thenReturn("pedro@escuela.com");

        when(alumnoRepository.generarMatricula(
                "Pedro", "Garcia", "Lopez"
        )).thenReturn("1234567890");

        when(alumnoMapper.requestAEntidad(
                request,
                "pedro@escuela.com",
                "1234567890"
        )).thenReturn(alumno);

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.registrar(request);

        // Assert
        assertNotNull(resultado);

        assertEquals(
                "pedro@escuela.com",
                resultado.email()
        );

        assertEquals(
                "1234567890",
                resultado.matricula()
        );

        verify(alumnoRepository).generarEmail(
                "Pedro", "Garcia", "Lopez"
        );

        verify(alumnoRepository).generarMatricula(
                "Pedro", "Garcia", "Lopez"
        );

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void registrar_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "", "Garcia", "Lopez"
        );

        when(alumnoRepository.generarEmail(
                "", "Garcia", "Lopez"
        )).thenReturn("alumno@escuela.com");

        when(alumnoRepository.generarMatricula(
                "", "Garcia", "Lopez"
        )).thenReturn("1234567890");

        when(alumnoMapper.requestAEntidad(
                request,
                "alumno@escuela.com",
                "1234567890"
        )).thenAnswer(invocacion -> {

            // Se ejecuta la validacion de la entidad real
            return Alumno.crear(
                    request.nombre(),
                    request.apellidoPaterno(),
                    request.apellidoMaterno()
            );
        });

        // Act + Assert
        assertThrows(
                DatoInvalidoException.class,
                () -> alumnoService.registrar(request)
        );

        verify(alumnoRepository, never())
                .saveAndFlush(any());
    }

    // =========================================
    // OBTENER POR ID
    // =========================================

    @Test
    void obtenerPorId_alumnoExistente_retornaAlumnoConPromedio() {

        // Arrange
        Alumno alumno = crearAlumno();

        agregarCalificacion(
                alumno, new BigDecimal("8.00")
        );

        agregarCalificacion(
                alumno, new BigDecimal("10.00")
        );

        List<DatosCalificacion> calificaciones = List.of(
                new DatosCalificacion(
                        "Matematicas",
                        "2026-01",
                        new BigDecimal("8.00")
                ),
                new DatosCalificacion(
                        "Java",
                        "2026-01",
                        new BigDecimal("10.00")
                )
        );

        AlumnoResponse response = crearResponse(
                alumno, calificaciones
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.obtenerPorId(1L);

        // Assert
        assertEquals(1L, resultado.id());

        assertEquals(
                new BigDecimal("9.00"),
                resultado.promedio()
        );

        assertEquals(
                2,
                resultado.calificaciones().size()
        );

        verify(alumnoRepository).findById(1L);

        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void obtenerPorId_sinCalificaciones_retornaPromedioCero() {

        // Arrange
        Alumno alumno = crearAlumno();

        AlumnoResponse response = crearResponse(
                alumno, List.of()
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.obtenerPorId(1L);

        // Assert
        assertEquals(
                new BigDecimal("0.00"),
                resultado.promedio()
        );

        assertTrue(
                resultado.calificaciones().isEmpty()
        );
    }

    @Test
    void obtenerPorId_conCalificacionesNulas_ignoraNulosEnPromedio() {

        // Arrange
        Alumno alumno = crearAlumno();

        agregarCalificacion(
                alumno, new BigDecimal("8.00")
        );

        agregarCalificacion(
                alumno, new BigDecimal("10.00")
        );

        Inscripcion inscripcionSinCalificacion =
                Inscripcion.crear();

        alumno.getInscripciones().add(
                inscripcionSinCalificacion
        );

        List<DatosCalificacion> calificaciones = List.of(
                new DatosCalificacion(
                        "Matematicas",
                        "2026-01",
                        new BigDecimal("8.00")
                ),
                new DatosCalificacion(
                        "Java",
                        "2026-01",
                        new BigDecimal("10.00")
                ),
                new DatosCalificacion(
                        "Historia",
                        "2026-01",
                        null
                )
        );

        AlumnoResponse response = crearResponse(
                alumno, calificaciones
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.obtenerPorId(1L);

        // Assert
        assertEquals(
                new BigDecimal("9.00"),
                resultado.promedio()
        );

        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(alumnoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> alumnoService.obtenerPorId(99L)
        );

        verify(alumnoRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(alumnoMapper);
    }

    // =========================================
    // LISTAR
    // =========================================

    @Test
    void listar_conAlumnos_retornaLista() {

        // Arrange
        Alumno alumno1 = crearAlumno();

        Alumno alumno2 = Alumno.builder()
                .id(2L)
                .nombre("Juan")
                .apellidoPaterno("Martinez")
                .apellidoMaterno("Perez")
                .email("juan@escuela.com")
                .matricula("0987654321")
                .build();

        AlumnoResponse response1 = crearResponse(
                alumno1, List.of()
        );

        AlumnoResponse response2 = crearResponse(
                alumno2, List.of()
        );

        when(alumnoRepository.findAll())
                .thenReturn(List.of(alumno1, alumno2));

        when(alumnoMapper.entidadAResponse(alumno1))
                .thenReturn(response1);

        when(alumnoMapper.entidadAResponse(alumno2))
                .thenReturn(response2);

        // Act
        List<AlumnoResponse> resultado =
                alumnoService.listar();

        // Assert
        assertEquals(
                List.of(response1, response2),
                resultado
        );

        verify(alumnoRepository).findAll();
    }

    @Test
    void listar_sinAlumnos_retornaListaVacia() {

        // Arrange
        when(alumnoRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<AlumnoResponse> resultado =
                alumnoService.listar();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(alumnoRepository).findAll();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException error =
                new RuntimeException(
                        "Error de base de datos"
                );

        when(alumnoRepository.findAll())
                .thenThrow(error);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> alumnoService.listar()
        );

        assertSame(error, resultado);

        verify(alumnoRepository, never())
                .saveAndFlush(any());
    }

    // =========================================
    // ACTUALIZAR
    // =========================================

    @Test
    void actualizar_cambiaNombre_regeneraMatriculaYEmail() {

        // Arrange
        Alumno alumno = crearAlumno();

        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Lopez"
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoRepository.generarEmail(
                "Juan", "Garcia", "Lopez"
        )).thenReturn("juan@escuela.com");

        when(alumnoRepository.generarMatricula(
                "Juan", "Garcia", "Lopez"
        )).thenReturn("0987654321");

        when(alumnoMapper.entidadAResponse(alumno))
                .thenAnswer(invocacion ->
                        crearResponse(alumno, List.of())
                );

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertEquals("Juan", alumno.getNombre());

        assertEquals(
                "juan@escuela.com",
                resultado.email()
        );

        assertEquals(
                "0987654321",
                resultado.matricula()
        );

        verify(alumnoRepository).generarEmail(
                "Juan", "Garcia", "Lopez"
        );

        verify(alumnoRepository).generarMatricula(
                "Juan", "Garcia", "Lopez"
        );

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_cambiaSoloApellidoMaterno_regeneraMatriculaYEmail() {

        // Arrange
        Alumno alumno = crearAlumno();

        AlumnoRequest request = new AlumnoRequest(
                "Pedro", "Garcia", "Perez"
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoRepository.generarEmail(
                "Pedro", "Garcia", "Perez"
        )).thenReturn("pedro.perez@escuela.com");

        when(alumnoRepository.generarMatricula(
                "Pedro", "Garcia", "Perez"
        )).thenReturn("1122334455");

        when(alumnoMapper.entidadAResponse(alumno))
                .thenAnswer(invocacion ->
                        crearResponse(alumno, List.of())
                );

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertEquals(
                "Perez",
                alumno.getApellidoMaterno()
        );

        assertEquals(
                "pedro.perez@escuela.com",
                resultado.email()
        );

        assertEquals(
                "1122334455",
                resultado.matricula()
        );

        verify(alumnoRepository).generarEmail(
                "Pedro", "Garcia", "Perez"
        );

        verify(alumnoRepository).generarMatricula(
                "Pedro", "Garcia", "Perez"
        );

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_sinCambiosEnDatos_noRegeneraNiGuarda() {

        // Arrange
        Alumno alumno = crearAlumno();

        AlumnoRequest request = crearRequest();

        AlumnoResponse response = crearResponse(
                alumno, List.of()
        );

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertEquals(response, resultado);

        verify(alumnoRepository, never())
                .generarEmail(
                        anyString(),
                        anyString(),
                        anyString()
                );

        verify(alumnoRepository, never())
                .generarMatricula(
                        anyString(),
                        anyString(),
                        anyString()
                );

        verify(alumnoRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        AlumnoRequest request = crearRequest();

        when(alumnoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> alumnoService.actualizar(
                        request, 99L
                )
        );

        verify(alumnoRepository, never())
                .saveAndFlush(any());
    }

    // =========================================
    // ELIMINAR
    // =========================================

    @Test
    void eliminar_sinInscripciones_eliminaAlumno() {

        // Arrange
        Alumno alumno = crearAlumno();

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(inscripcionRepository.existsByAlumnoId(1L))
                .thenReturn(false);

        // Act
        alumnoService.eliminar(1L);

        // Assert
        verify(alumnoRepository).delete(alumno);

        verify(alumnoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {

        // Arrange
        Alumno alumno = crearAlumno();

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(inscripcionRepository.existsByAlumnoId(1L))
                .thenReturn(true);

        // Act + Assert
        assertThrows(
                EntidadRelacionadaException.class,
                () -> alumnoService.eliminar(1L)
        );

        verify(alumnoRepository, never())
                .delete(any(Alumno.class));

        verify(alumnoRepository, never())
                .saveAndFlush(any());

        verify(alumnoRepository, never()).flush();
    }

    // =========================================
    // OBTENER ALUMNO
    // =========================================

    @Test
    void obtenerAlumno_idExistente_retornaEntidad() {

        // Arrange
        Alumno alumno = crearAlumno();

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        // Act
        Alumno resultado =
                alumnoService.obtenerAlumno(1L);

        // Assert
        assertSame(alumno, resultado);
    }

    @Test
    void obtenerAlumno_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(alumnoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> alumnoService.obtenerAlumno(99L)
        );

        verify(alumnoRepository, never())
                .saveAndFlush(any());
    }
}