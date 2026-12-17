package com.esucar.mensajes.controller;

import com.esucar.mensajes.dto.Dtos;
import com.esucar.mensajes.model.Mensaje;
import com.esucar.mensajes.repository.MensajeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final MensajeRepository repo;

    public MensajeController(MensajeRepository repo) {
        this.repo = repo;
    }

    // Enviar un mensaje (lo usan el alumno y el docente).
    // NO hay respuesta automatica: solo se guarda lo que se envia.
    @PostMapping
    public ResponseEntity<?> enviar(@RequestBody Dtos.EnviarRequest r) {
        if (r.alumnoId() == null || r.codigo() == null || r.codigo().isBlank()
                || r.unidad() == null || r.material() == null) {
            return error(HttpStatus.BAD_REQUEST, "Faltan datos de la conversacion");
        }
        if (r.texto() == null || r.texto().isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "El mensaje esta vacio");
        }
        String texto = r.texto().trim();
        if (texto.length() > 1000) {
            return error(HttpStatus.BAD_REQUEST, "El mensaje es demasiado largo (maximo 1000 caracteres)");
        }

        Mensaje m = repo.save(new Mensaje(
                r.alumnoId(), r.alumnoNombre(), r.codigo(), r.unidad(), r.material(),
                texto, Boolean.TRUE.equals(r.deDocente())));
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(m));
    }

    // Los mensajes de una conversacion (un alumno + un material)
    @GetMapping("/conversacion")
    public List<Dtos.MensajeResponse> conversacion(@RequestParam Long alumnoId,
                                                   @RequestParam String codigo,
                                                   @RequestParam int unidad,
                                                   @RequestParam int material) {
        return repo.findByAlumnoIdAndCodigoAndUnidadAndMaterialOrderByIdAsc(alumnoId, codigo, unidad, material)
                .stream().map(this::respuesta).toList();
    }

    // Lista "Mensajes" del alumno: una fila por material, la mas reciente primero
    @GetMapping("/alumno/{alumnoId}")
    public List<Dtos.ConversacionResponse> delAlumno(@PathVariable Long alumnoId) {
        List<Dtos.ConversacionResponse> lista = new ArrayList<>();
        for (Mensaje ultimo : ultimosPorConversacion(repo.findByAlumnoIdOrderByIdDesc(alumnoId))) {
            lista.add(new Dtos.ConversacionResponse(
                    ultimo.getCodigo(), ultimo.getUnidad(), ultimo.getMaterial(),
                    ultimo.getTexto(), hora(ultimo), ultimo.isDeDocente()));
        }
        return lista;
    }

    // Lista del docente: todas las consultas, primero las que esperan respuesta
    @GetMapping("/docente")
    public List<Dtos.ConsultaResponse> paraDocente() {
        List<Dtos.ConsultaResponse> lista = new ArrayList<>();
        for (Mensaje ultimo : ultimosPorConversacion(repo.findAllByOrderByIdDesc())) {
            lista.add(new Dtos.ConsultaResponse(
                    ultimo.getAlumnoId(), nombreAlumno(ultimo), ultimo.getCodigo(),
                    ultimo.getUnidad(), ultimo.getMaterial(), ultimo.getTexto(), hora(ultimo),
                    !ultimo.isDeDocente()));
        }
        // sort es estable: dentro de cada grupo se mantiene "mas reciente primero"
        lista.sort(Comparator.comparing((Dtos.ConsultaResponse c) -> !c.sinResponder()));
        return lista;
    }

    // Cuantas consultas esperan respuesta (para el globito del docente)
    @GetMapping("/docente/pendientes")
    public Dtos.Cantidad pendientes() {
        int n = 0;
        for (Mensaje ultimo : ultimosPorConversacion(repo.findAllByOrderByIdDesc())) {
            if (!ultimo.isDeDocente()) n++;
        }
        return new Dtos.Cantidad(n);
    }

    // Recibe mensajes del mas nuevo al mas viejo y deja solo el ultimo de cada conversacion
    private List<Mensaje> ultimosPorConversacion(List<Mensaje> mensajes) {
        Map<String, Mensaje> ultimos = new LinkedHashMap<>();
        for (Mensaje m : mensajes) {
            String clave = m.getAlumnoId() + "|" + m.getCodigo() + "|" + m.getUnidad() + "|" + m.getMaterial();
            ultimos.putIfAbsent(clave, m);
        }
        return new ArrayList<>(ultimos.values());
    }

    // El nombre del alumno se toma de sus propios mensajes
    private String nombreAlumno(Mensaje ultimo) {
        if (!ultimo.isDeDocente() && ultimo.getAlumnoNombre() != null) return ultimo.getAlumnoNombre();
        return repo.findByAlumnoIdOrderByIdDesc(ultimo.getAlumnoId()).stream()
                .filter(m -> !m.isDeDocente() && m.getAlumnoNombre() != null)
                .map(Mensaje::getAlumnoNombre)
                .findFirst()
                .orElse("Alumno");
    }

    private String hora(Mensaje m) {
        return m.getFecha() == null ? "" : m.getFecha().format(HORA);
    }

    private Dtos.MensajeResponse respuesta(Mensaje m) {
        return new Dtos.MensajeResponse(m.getId(), m.getTexto(), m.isDeDocente(), hora(m));
    }

    private ResponseEntity<Dtos.Mensaje> error(HttpStatus estado, String texto) {
        return ResponseEntity.status(estado).body(new Dtos.Mensaje(texto));
    }
}
