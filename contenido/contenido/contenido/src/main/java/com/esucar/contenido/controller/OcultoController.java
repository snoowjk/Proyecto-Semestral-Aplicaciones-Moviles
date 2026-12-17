package com.esucar.contenido.controller;

import com.esucar.contenido.dto.Dtos;
import com.esucar.contenido.model.MaterialOculto;
import com.esucar.contenido.repository.MaterialOcultoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ocultos")
public class OcultoController {

    private final MaterialOcultoRepository repo;

    public OcultoController(MaterialOcultoRepository repo) {
        this.repo = repo;
    }

    // Lista de materiales de ejemplo eliminados por el docente
    @GetMapping
    public List<Dtos.OcultoDto> listar() {
        return repo.findAll().stream()
                .map(o -> new Dtos.OcultoDto(o.getCodigo(), o.getUnidad(), o.getTitulo()))
                .toList();
    }

    // El docente elimina (oculta) un material de ejemplo
    @PostMapping
    public ResponseEntity<?> ocultar(@RequestBody Dtos.OcultoDto r) {
        if (r.codigo() == null || r.codigo().isBlank() || r.unidad() == null
                || r.titulo() == null || r.titulo().isBlank()) {
            return ResponseEntity.badRequest().body(new Dtos.Mensaje("Faltan datos"));
        }
        if (!repo.existsByCodigoAndUnidadAndTitulo(r.codigo(), r.unidad(), r.titulo())) {
            repo.save(new MaterialOculto(r.codigo(), r.unidad(), r.titulo()));
        }
        return ResponseEntity.ok(r);
    }
}