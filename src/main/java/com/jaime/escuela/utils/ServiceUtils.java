package com.jaime.escuela.utils;

import com.jaime.escuela.exceptions.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;

@Slf4j
public class ServiceUtils {

    public static <E, ID> E obtenerEntidadOException(
            JpaRepository<E, ID> repository,
            ID id,
            Class<E> clase
    ) {

        String entidad = clase.getSimpleName();

        log.info("Buscando {} con id: {}", entidad, id);

        return repository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException(
                        entidad + " no encontrado con id: " + id));
    }
}