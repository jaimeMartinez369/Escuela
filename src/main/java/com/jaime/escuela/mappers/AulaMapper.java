package com.jaime.escuela.mappers;

import com.jaime.escuela.dto.aulas.AulaRequest;
import com.jaime.escuela.dto.aulas.AulaResponse;
import com.jaime.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements CommonMapper<AulaRequest, AulaResponse, Aula> {

    @Override
    public Aula requestAEntidad(AulaRequest request) {
        return request == null
                ? null
                : Aula.crear(request.nombre(), request.capacidad());
    }

    @Override
    public AulaResponse entidadAResponse(Aula aula) {
        return aula == null
                ? null
                : new AulaResponse(
                aula.getId(),
                aula.getNombre(),
                aula.getCapacidad());
    }
}
