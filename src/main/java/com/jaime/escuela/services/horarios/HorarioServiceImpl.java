package com.jaime.escuela.services.horarios;

import com.jaime.escuela.dto.horarios.HorarioRequest;
import com.jaime.escuela.dto.horarios.HorarioResponse;
import com.jaime.escuela.entities.Grupo;
import com.jaime.escuela.entities.Horario;
import com.jaime.escuela.enums.DiaSemana;
import com.jaime.escuela.exceptions.ConflictoException;
import com.jaime.escuela.mappers.HorarioMapper;
import com.jaime.escuela.repositories.GrupoRepository;
import com.jaime.escuela.repositories.HorarioRepository;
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
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;
    private final GrupoRepository grupoRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listar() {
        log.info("Listando todos los horarios");
        return horarioRepository.findAll().stream()
                .map(horarioMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {
        log.info("Obteniendo horario con id: {}", id);
        return horarioMapper.entidadAResponse(obtenerHorario(id));
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {
        log.info("Registrando nuevo horario...");

        Grupo grupo = obtenerGrupo(request.idGrupo());
        Horario horario = horarioMapper.requestAEntidad(request, grupo);

        validarTraslapes(horario, grupo);

        horarioRepository.saveAndFlush(horario);

        log.info("Nuevo horario {} registrado", horario.obtenerHorario());

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {
        Horario horario = obtenerHorario(id);

        log.info("Actualizando horario con id: {}", id);

        Grupo grupo = obtenerGrupo(request.idGrupo());
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia());

        horario.actualizar(grupo, dia, request.horaInicio(), request.horaFin());

        validarTraslapesActualizacion(horario, grupo, id);

        horarioRepository.saveAndFlush(horario);

        log.info("Horario {} actualizado", id);

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public void eliminar(Long id) {
        Horario horario = obtenerHorario(id);

        log.info("Eliminando horario con id: {}", id);

        horarioRepository.delete(horario);
        horarioRepository.flush();

        log.info("Horario {} eliminado", id);
    }

    private Horario obtenerHorario(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                horarioRepository, id, Horario.class);
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private void validarTraslapes(Horario horario, Grupo grupo) {
        log.info("Validando traslapes de horario para grupo y aula...");

        if (horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                grupo.getId(), horario.getDiaSemana(), horario.getHoraFin(), horario.getHoraInicio()))
            throw new ConflictoException(
                    "El horario se traslapa con otro horario ya asignado al mismo grupo");

        if (horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                grupo.getAula().getId(), grupo.getPeriodo(), horario.getDiaSemana(),
                horario.getHoraFin(), horario.getHoraInicio()))
            throw new ConflictoException(
                    "El horario se traslapa con otro horario en la misma aula durante el periodo " + grupo.getPeriodo());
    }

    private void validarTraslapesActualizacion(Horario horario, Grupo grupo, Long id) {
        log.info("Validando traslapes de horario en actualización...");

        if (horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                grupo.getId(), horario.getDiaSemana(), horario.getHoraFin(), horario.getHoraInicio(), id))
            throw new ConflictoException(
                    "El horario se traslapa con otro horario ya asignado al mismo grupo");

        if (horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                grupo.getAula().getId(), grupo.getPeriodo(), horario.getDiaSemana(),
                horario.getHoraFin(), horario.getHoraInicio(), id))
            throw new ConflictoException(
                    "El horario se traslapa con otro horario en la misma aula durante el periodo " + grupo.getPeriodo());
    }
}