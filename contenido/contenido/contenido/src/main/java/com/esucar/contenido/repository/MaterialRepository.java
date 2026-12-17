package com.esucar.contenido.repository;

import com.esucar.contenido.model.MaterialPublicado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<MaterialPublicado, Long> {
    // Siempre en orden de id: asi todos los celulares los ponen en la misma posicion
    List<MaterialPublicado> findAllByOrderByIdAsc();
}
