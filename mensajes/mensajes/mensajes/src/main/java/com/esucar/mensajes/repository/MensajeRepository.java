package com.esucar.mensajes.repository;

import com.esucar.mensajes.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    // Una conversacion completa, en orden
    List<Mensaje> findByAlumnoIdAndCodigoAndUnidadAndMaterialOrderByIdAsc(
            Long alumnoId, String codigo, int unidad, int material);

    // Todos los mensajes de un alumno, el mas nuevo primero
    List<Mensaje> findByAlumnoIdOrderByIdDesc(Long alumnoId);

    // Todos los mensajes, el mas nuevo primero (para el docente)
    List<Mensaje> findAllByOrderByIdDesc();
}
