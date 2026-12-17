package com.esucar.contenido.controller;

import com.esucar.contenido.dto.Dtos;
import com.esucar.contenido.model.MaterialPublicado;
import com.esucar.contenido.repository.MaterialRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private static final Set<String> TIPOS = Set.of("PDF", "PPTX", "Video");

    private final MaterialRepository repo;
    private final Path carpeta;

    public MaterialController(MaterialRepository repo,
                              @Value("${esucar.carpeta-archivos}") String carpetaArchivos) throws IOException {
        this.repo = repo;
        this.carpeta = Paths.get(carpetaArchivos).toAbsolutePath().normalize();
        Files.createDirectories(this.carpeta);
    }

    // Todos los materiales publicados por los docentes
    @GetMapping
    public List<Dtos.MaterialResponse> listar() {
        return repo.findAllByOrderByIdAsc().stream().map(this::respuesta).toList();
    }

    // El docente sube un material a una unidad (formulario multipart con el archivo)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> publicar(@RequestParam String codigo,
                                      @RequestParam int unidad,
                                      @RequestParam String titulo,
                                      @RequestParam String tipo,
                                      @RequestParam(required = false) String docente,
                                      @RequestParam("archivo") MultipartFile archivo) {
        if (codigo.isBlank() || titulo.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "Completa todos los campos");
        }
        if (unidad < 0) {
            return error(HttpStatus.BAD_REQUEST, "Unidad no valida");
        }
        if (!TIPOS.contains(tipo)) {
            return error(HttpStatus.BAD_REQUEST, "Tipo de archivo no valido");
        }
        if (archivo == null || archivo.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Adjunta un archivo");
        }

        String original = limpiarNombre(archivo.getOriginalFilename());
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String guardado = UUID.randomUUID() + extension;

        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, carpeta.resolve(guardado), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el archivo");
        }

        MaterialPublicado m = repo.save(new MaterialPublicado(
                codigo.trim(), unidad, titulo.trim(), tipo, original, guardado, archivo.getSize(),
                docente == null ? "" : docente.trim()));
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(m));
    }

    // Descargar el archivo de un material (para verlo sin internet)
    @GetMapping("/{id}/archivo")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) {
        MaterialPublicado m = repo.findById(id).orElse(null);
        if (m == null) return ResponseEntity.notFound().build();

        Path ruta = carpeta.resolve(m.getArchivoGuardado()).normalize();
        if (!ruta.startsWith(carpeta) || !Files.exists(ruta)) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(m.getNombreArchivo(), StandardCharsets.UTF_8).build().toString())
                .body(new FileSystemResource(ruta));
    }

    // El docente elimina un material: se borra el registro y el archivo
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        MaterialPublicado m = repo.findById(id).orElse(null);
        if (m == null) return error(HttpStatus.NOT_FOUND, "El material no existe");

        try {
            Path ruta = carpeta.resolve(m.getArchivoGuardado()).normalize();
            if (ruta.startsWith(carpeta)) Files.deleteIfExists(ruta);
        } catch (IOException e) {
            // si el archivo ya no estaba, igual se borra el registro
        }

        repo.delete(m);
        return ResponseEntity.ok(new Dtos.Mensaje("Material eliminado"));
    }

    // Deja solo el nombre del archivo, sin carpetas ni caracteres raros
    private String limpiarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) return "archivo";
        String soloNombre = Paths.get(nombre.replace("\\", "/")).getFileName().toString();
        String limpio = soloNombre.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        return limpio.isEmpty() ? "archivo" : limpio;
    }

    private Dtos.MaterialResponse respuesta(MaterialPublicado m) {
        return new Dtos.MaterialResponse(m.getId(), m.getCodigo(), m.getUnidad(), m.getTitulo(), m.getTipo(),
                m.getNombreArchivo(), m.getTamano(), m.getDocente());
    }

    private ResponseEntity<Dtos.Mensaje> error(HttpStatus estado, String texto) {
        return ResponseEntity.status(estado).body(new Dtos.Mensaje(texto));
    }
}