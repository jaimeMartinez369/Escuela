package com.jaime.escuela.mappers;

import com.jaime.escuela.dto.datos.*;
import com.jaime.escuela.dto.grupos.GrupoRequest;
import com.jaime.escuela.dto.grupos.GrupoResponse;
import com.jaime.escuela.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GrupoMapper implements CommonMapper<GrupoRequest, GrupoResponse, Grupo> {

    @Override
    public Grupo requestAEntidad(GrupoRequest request) {
        return request == null
                ? null
                : Grupo.crear(request.periodo());
    }

    public Grupo requestAEntidad(GrupoRequest request, Curso curso, Maestro maestro, Aula aula) {
        if (request == null) {
            return null;
        }
        Grupo grupo = requestAEntidad(request);

        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);

        return grupo;
    }

    @Override
    public GrupoResponse entidadAResponse(Grupo grupo) {
        return grupo == null
                ? null
                : new GrupoResponse(
                grupo.getId(),
                entidadADatosCurso(grupo),
                entidadADatosMaestro(grupo),
                entidadADatosAula(grupo),
                grupo.getHorarios() == null
                        ? List.of()
                        : grupo.getHorarios().stream()
                        .map(Horario::obtenerHorario)
                        .toList(),
                grupo.getPeriodo());
    }

    public DatosCurso entidadADatosCurso(Grupo entidad) {
        if (entidad.getCurso() == null) {
            return null;
        }
        return new DatosCurso(
                entidad.getCurso().getNombre(),
                entidad.getCurso().getDescripcion(),
                entidad.getCurso().getCreditos()
        );
    }

    public DatosMaestro entidadADatosMaestro(Grupo entidad) {
        if (entidad.getMaestro() == null) {
            return null;
        }
        return new DatosMaestro(
                entidad.getMaestro().obtenerNombreCompleto(),
                entidad.getMaestro().getEmail(),
                entidad.getMaestro().getTelefono()
        );
    }

    public DatosAula entidadADatosAula(Grupo entidad) {
        if (entidad.getAula() == null) {
            return null;
        }
        return new DatosAula(
                entidad.getAula().getNombre(),
                entidad.getAula().getCapacidad()
        );
    }

    public DatosGrupo entidadADatosGrupo(Grupo grupo) {
        return grupo == null
                ? null
                : new DatosGrupo(
                grupo.getCurso().getNombre(),
                grupo.getMaestro().obtenerNombreCompleto(),
                grupo.getAula().getNombre(),
                grupo.getPeriodo());
    }
}