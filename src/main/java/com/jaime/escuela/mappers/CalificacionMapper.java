package com.jaime.escuela.mappers;

import com.jaime.escuela.dto.calificaciones.CalificacionRequest;
import com.jaime.escuela.dto.calificaciones.CalificacionResponse;
import com.jaime.escuela.dto.datos.DatosAlumno;
import com.jaime.escuela.dto.datos.DatosGrupo;
import com.jaime.escuela.dto.datos.DatosInscripcion;
import com.jaime.escuela.entities.Calificacion;
import com.jaime.escuela.entities.Inscripcion;
import com.jaime.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalificacionMapper implements CommonMapper<CalificacionRequest, CalificacionResponse, Calificacion> {

    @Override
    public Calificacion requestAEntidad(CalificacionRequest request) {
        return request == null
                ? null
                : Calificacion.crear(request.calificacion());
    }

    public Calificacion requestAEntidad(CalificacionRequest request, Inscripcion inscripcion) {
        if (request == null) {
            return null;
        }
        Calificacion calificacion = requestAEntidad(request);
        calificacion.asignarDatosInscripcion(inscripcion);
        return calificacion;
    }

    @Override
    public CalificacionResponse entidadAResponse(Calificacion entidad) {
        return entidad == null
                ? null
                : new CalificacionResponse(
                entidad.getId(),
                entidadADatosInscripcion(entidad),
                entidad.getCalificacion(),
                StringCustomUtils.localDateAString(entidad.getFechaRegistro())
        );
    }

    public DatosInscripcion entidadADatosInscripcion(Calificacion entidad) {
        if (entidad == null || entidad.getInscripcion() == null) {
            return null;
        }
        return new DatosInscripcion(
                entidadADatosAlumno(entidad),
                entidadADatosGrupo(entidad),
                StringCustomUtils.localDateAString(entidad.getInscripcion().getFechaInscripcion())
        );
    }

    public DatosAlumno entidadADatosAlumno(Calificacion entidad) {
        if (entidad == null || entidad.getInscripcion() == null || entidad.getInscripcion().getAlumno() == null) {
            return null;
        }
        return new DatosAlumno(
                entidad.getInscripcion().getAlumno().obtenerNombreCompleto(),
                entidad.getInscripcion().getAlumno().getMatricula(),
                entidad.getInscripcion().getAlumno().getEmail(),
                StringCustomUtils.localDateAString(entidad.getInscripcion().getAlumno().getFechaIngreso())
        );
    }

    public DatosGrupo entidadADatosGrupo(Calificacion entidad) {
        if (entidad == null || entidad.getInscripcion() == null || entidad.getInscripcion().getGrupo() == null) {
            return null;
        }
        return new DatosGrupo(
                entidad.getInscripcion().getGrupo().getCurso().getNombre(),
                entidad.getInscripcion().getGrupo().getMaestro().obtenerNombreCompleto(),
                entidad.getInscripcion().getGrupo().getAula().getNombre(),
                entidad.getInscripcion().getGrupo().getPeriodo()
        );
    }
}