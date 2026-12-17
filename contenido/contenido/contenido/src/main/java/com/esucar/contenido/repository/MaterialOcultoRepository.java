package com.esucar.contenido.repository;

import com.esucar.contenido.model.MaterialOculto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialOcultoRepository extends JpaRepository<MaterialOculto, Long> {
    boolean existsByCodigoAndUnidadAndTitulo(String codigo, int unidad, String titulo);
}