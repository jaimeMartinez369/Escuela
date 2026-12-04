package com.jaime.escuela.services.calificaciones;

import com.jaime.escuela.dto.calificaciones.CalificacionRequest;
import com.jaime.escuela.dto.calificaciones.CalificacionResponse;
import com.jaime.escuela.entities.Calificacion;
import com.jaime.escuela.entities.Inscripcion;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.mappers.CalificacionMapper;
import com.jaime.escuela.repositories.CalificacionRepository;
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
public class CalificacionServiceImpl implements CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionResponse> listar() {
        log.info("Listando todas las calificaciones");
        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionResponse obtenerPorId(Long id) {
        log.info("Obteniendo calificación con id: {}", id);
        return calificacionMapper.entidadAResponse(obtenerCalificacion(id));
    }

    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {
        log.info("Registrando nueva calificación...");

        Inscripcion inscripcion = obtenerInscripcion(request.idInscripcion());

        validarInscripcionUnica(request.idInscripcion());

        Calificacion calificacion = calificacionMapper.requestAEntidad(request, inscripcion);
        inscripcion.asignarDatosCalificacion(calificacion);

        calificacionRepository.saveAndFlush(calificacion);

        log.info("Nueva calificación {} registrada para la inscripción {}",
                calificacion.getId(), inscripcion.getId());

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {
        Calificacion calificacion = obtenerCalificacion(id);

        log.info("Actualizando calificación con id: {}", id);

        Inscripcion inscripcion = obtenerInscripcion(request.idInscripcion());

        validarCambioInscripcionUnica(request.idInscripcion(), id);

        if (calificacion.getInscripcion() != null
                && !calificacion.getInscripcion().getId().equals(inscripcion.getId())) {
            calificacion.getInscripcion().asignarDatosCalificacion(null);
        }

        calificacion.actualizar(inscripcion, request.calificacion());
        inscripcion.asignarDatosCalificacion(calificacion);

        calificacionRepository.saveAndFlush(calificacion);

        log.info("Calificación {} actualizada", id);

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public void eliminar(Long id) {
        Calificacion calificacion = obtenerCalificacion(id);

        log.info("Eliminando calificación con id: {}", id);

        if (calificacion.getInscripcion() != null) {
            calificacion.getInscripcion().asignarDatosCalificacion(null);
        }

        calificacionRepository.delete(calificacion);
        calificacionRepository.flush();

        log.info("Calificación {} eliminada", id);
    }

    private Calificacion obtenerCalificacion(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                calificacionRepository, id, Calificacion.class);
    }

    private Inscripcion obtenerInscripcion(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                inscripcionRepository, id, Inscripcion.class);
    }

    private void validarInscripcionUnica(Long idInscripcion) {
        log.info("Validando que la inscripción {} no tenga calificación previa...", idInscripcion);

        if (calificacionRepository.existsByInscripcionId(idInscripcion))
            throw new ConflictoException(
                    "La inscripción ya tiene una calificación registrada");
    }

    private void validarCambioInscripcionUnica(Long idInscripcion, Long id) {
        log.info("Validando cambio en calificación única para inscripción {}...", idInscripcion);

        if (calificacionRepository.existsByInscripcionIdAndIdNot(idInscripcion, id))
            throw new ConflictoException(
                    "La inscripción ya tiene una calificación registrada");
    }
}