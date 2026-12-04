package com.jaime.escuela.services.inscripciones;

import com.jaime.escuela.dto.inscripciones.InscripcionRequest;
import com.jaime.escuela.dto.inscripciones.InscripcionResponse;
import com.jaime.escuela.entities.Alumno;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Inscripcion;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.mappers.InscripcionMapper;
import com.jaime.escuela.repositories.AlumnoRepository;
import com.jaime.escuela.repositories.CalificacionRepository;
import com.jaime.escuela.repositories.GrupoRepository;
import com.jaime.escuela.repositories.InscripcionRepository;
import com.jaime.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InscripcionServiceImpl implements InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final CalificacionRepository calificacionRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {
        log.info("Listando todas las inscripciones");
        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorId(Long id) {
        log.info("Obteniendo inscripción con id: {}", id);
        return inscripcionMapper.entidadAResponse(obtenerInscripcion(id));
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {
        log.info("Registrando nueva inscripción...");

        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());

        validarCombinacionUnica(request);

        Inscripcion inscripcion = inscripcionMapper.requestAEntidad(request, alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Nueva inscripción {} registrada", inscripcion.getId());

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {
        Inscripcion inscripcion = obtenerInscripcion(id);

        log.info("Actualizando inscripción con id: {}", id);

        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());

        validarCambiosUnicos(request, id);

        inscripcion.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Inscripción {} actualizada", id);

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public void eliminar(Long id) {
        Inscripcion inscripcion = obtenerInscripcion(id);

        log.info("Eliminando inscripción con id: {}", id);

        if (calificacionRepository.existsByInscripcionId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar la inscripción ya que tiene una calificación asociada");

        inscripcionRepository.delete(inscripcion);
        inscripcionRepository.flush();

        log.info("Inscripción {} eliminada", id);
    }

    private Inscripcion obtenerInscripcion(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                inscripcionRepository, id, Inscripcion.class);
    }

    private Alumno obtenerAlumno(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                alumnoRepository, id, Alumno.class);
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private void validarCombinacionUnica(InscripcionRequest request) {
        log.info("Validando que el alumno no esté inscrito previamente en el grupo...");

        if (inscripcionRepository.existsByAlumnoIdAndGrupoId(request.idAlumno(), request.idGrupo()))
            throw new ConflictoException(
                    "El alumno ya se encuentra inscrito en este grupo");
    }

    private void validarCambiosUnicos(InscripcionRequest request, Long id) {
        log.info("Validando cambio en combinación única de alumno y grupo...");

        if (inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(request.idAlumno(), request.idGrupo(), id))
            throw new ConflictoException(
                    "El alumno ya se encuentra inscrito en este grupo");
    }
}