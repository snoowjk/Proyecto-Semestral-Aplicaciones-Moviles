package com.esucar.contenido.repository;

import com.esucar.contenido.model.Progreso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgresoRepository extends JpaRepository<Progreso, Long> {
    List<Progreso> findByAlumnoId(Long alumnoId);

    Optional<Progreso> findByAlumnoIdAndCodigoAndUnidadAndTitulo(Long alumnoId, String codigo, int unidad, String titulo);
}
