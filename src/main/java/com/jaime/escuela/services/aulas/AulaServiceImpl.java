package com.jaime.escuela.services.aulas;

import com.jaime.escuela.dto.aulas.AulaRequest;
import com.jaime.escuela.dto.aulas.AulaResponse;
import com.jaime.escuela.entities.Aula;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.exceptions.EntidadRelacionadaException;
import com.jaime.escuela.mappers.AulaMapper;
import com.jaime.escuela.repositories.AulaRepository;
import com.jaime.escuela.repositories.GrupoRepository;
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
public class AulaServiceImpl implements AulaService{
    private final AulaMapper aulaMapper;
    private final AulaRepository aulaRepository;
    private final GrupoRepository grupoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AulaResponse> listar() {
        return aulaRepository.findAll().stream()
                .map(aulaMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AulaResponse obtenerPorId(Long id) {

        log.info("Obteniendo Aula con id: {}", id);
        Aula aula = obtenerAula(id);
        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public AulaResponse registrar(AulaRequest request) {

        log.info("Registrando Aulas");
        validarDatosUnicos(request);

        Aula aula = aulaMapper.requestAEntidad(request);
        aulaRepository.saveAndFlush(aula);

        log.info("Nueva Aula  {} registrado", aula);

        return aulaMapper.entidadAResponse(aula);

    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {
        Aula aula = obtenerAula(id);
        log.info("Actualizando Aula con id: {}", id);
        validarCambiosUnicos(request, id);
        aula.actualizar(
                request.nombre(),
                request.capacidad()
        );
        aulaRepository.saveAndFlush(aula);
        return aulaMapper.entidadAResponse(aula);
    }


    @Override
    public void eliminar(Long id) {
        Aula aula = obtenerAula(id);

        log.info("Eliminando aula con el id: {}", id);

        if (grupoRepository.existsByAulaId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el aula ya que tiene grupos asignados");

        aulaRepository.delete(aula);
        aulaRepository.flush();

        log.info("Aula {} eliminada", aula.getNombre());
    }

    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                aulaRepository, id, Aula.class
        );
    }

    private void validarDatosUnicos(AulaRequest request) {

        log.info("Validando nombre único...");

        if (aulaRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe un aula registrada con el nombre: " +
                    request.nombre());
    }

    private void validarCambiosUnicos(AulaRequest request, Long id) {

        log.info("Validando cambio en nombre único...");

        if (aulaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe una aula registrada con el nombre: " +
                    request.nombre());
    }
}
