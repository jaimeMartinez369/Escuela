package com.jaime.escuela.mappers;

import com.jaime.escuela.dto.datos.DatosGrupo;
import com.jaime.escuela.dto.horarios.HorarioRequest;
import com.jaime.escuela.dto.horarios.HorarioResponse;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Horario;
import com.jaime.escuela.enums.DiaSemana;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HorarioMapper implements CommonMapper<HorarioRequest, HorarioResponse, Horario> {

    @Override
    public Horario requestAEntidad(HorarioRequest request) {
        return request == null
                ? null
                : Horario.crear(
                DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia()),
                request.horaInicio(),
                request.horaFin()
        );
    }

    public Horario requestAEntidad(HorarioRequest request, Grupo grupo) {
        if (request == null) {
            return null;
        }
        Horario horario = requestAEntidad(request);
        horario.asignarDatosGrupo(grupo);
        return horario;
    }

    @Override
    public HorarioResponse entidadAResponse(Horario entidad) {
        return entidad == null
                ? null
                : new HorarioResponse(
                entidad.getId(),
                entidadADatosGrupo(entidad),
                entidad.obtenerHorario()
        );
    }

    public DatosGrupo entidadADatosGrupo(Horario entidad) {
        if (entidad.getGrupo() == null) {
            return null;
        }
        return new DatosGrupo(
                entidad.getGrupo().getCurso().getNombre(),
                entidad.getGrupo().getMaestro().obtenerNombreCompleto(),
                entidad.getGrupo().getAula().getNombre(),
                entidad.getGrupo().getPeriodo()
        );
    }
}