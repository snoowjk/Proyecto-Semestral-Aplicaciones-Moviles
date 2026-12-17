package com.esucar.contenido.controller;

import com.esucar.contenido.dto.Dtos;
import com.esucar.contenido.model.Progreso;
import com.esucar.contenido.repository.ProgresoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/progreso")
public class ProgresoController {

    private static final Set<String> ESTADOS = Set.of("Revisado", "Pendiente", "Reproducir");

    private final ProgresoRepository repo;

    public ProgresoController(ProgresoRepository repo) {
        this.repo = repo;
    }

    // Todo el avance de un alumno
    @GetMapping("/{alumnoId}")
    public List<Dtos.ProgresoResponse> delAlumno(@PathVariable Long alumnoId) {
        return repo.findByAlumnoId(alumnoId).stream()
                .map(p -> new Dtos.ProgresoResponse(p.getCodigo(), p.getUnidad(), p.getTitulo(), p.getEstado()))
                .toList();
    }

    // Guarda (o actualiza) el estado de un material para un alumno
    @PutMapping
    public ResponseEntity<?> guardar(@RequestBody Dtos.ProgresoRequest r) {
        if (r.alumnoId() == null || r.codigo() == null || r.unidad() == null
                || r.titulo() == null || r.estado() == null) {
            return ResponseEntity.badRequest().body(new Dtos.Mensaje("Faltan datos"));
        }
        if (!ESTADOS.contains(r.estado())) {
            return ResponseEntity.badRequest().body(new Dtos.Mensaje("Estado no valido"));
        }

        Progreso p = repo.findByAlumnoIdAndCodigoAndUnidadAndTitulo(r.alumnoId(), r.codigo(), r.unidad(), r.titulo())
                .orElseGet(() -> new Progreso(r.alumnoId(), r.codigo(), r.unidad(), r.titulo(), r.estado()));
        p.setEstado(r.estado());
        repo.save(p);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new Dtos.ProgresoResponse(p.getCodigo(), p.getUnidad(), p.getTitulo(), p.getEstado()));
    }
}
