package com.esucar.usuarios.controller;

import com.esucar.usuarios.dto.Dtos;
import com.esucar.usuarios.model.Usuario;
import com.esucar.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Value("${esucar.codigo-docente}")
    private String codigoDocente;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Dtos.RegistroRequest r) {
        if (vacio(r.nombre()) || vacio(r.correo()) || vacio(r.clave())) {
            return error(HttpStatus.BAD_REQUEST, "Completa todos los campos");
        }
        String clave = r.clave();
        if (clave.length() < 8
                || clave.chars().noneMatch(Character::isLetter)
                || clave.chars().noneMatch(Character::isDigit)) {
            return error(HttpStatus.BAD_REQUEST, "La contraseña debe tener 8 caracteres, letras y números");
        }

        String correo = r.correo().trim().toLowerCase();
        if (repo.existsByCorreo(correo)) {
            return error(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        }

        boolean esDocente = "DOCENTE".equalsIgnoreCase(r.rol());
        if (esDocente && !codigoDocente.equals(r.codigoDocente())) {
            return error(HttpStatus.FORBIDDEN, "El código de docente es incorrecto");
        }

        Usuario u = repo.save(new Usuario(
                r.nombre().trim(), correo, encoder.encode(clave),
                esDocente ? "DOCENTE" : "ESTUDIANTE"));
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(u));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Dtos.LoginRequest r) {
        if (vacio(r.correo()) || vacio(r.clave())) {
            return error(HttpStatus.BAD_REQUEST, "Completa todos los campos");
        }
        Optional<Usuario> u = repo.findByCorreo(r.correo().trim().toLowerCase());
        if (u.isEmpty() || !encoder.matches(r.clave(), u.get().getContrasena())) {
            return error(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return ResponseEntity.ok(respuesta(u.get()));
    }

    private boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    private Dtos.UsuarioResponse respuesta(Usuario u) {
        return new Dtos.UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }

    private ResponseEntity<Dtos.Mensaje> error(HttpStatus estado, String texto) {
        return ResponseEntity.status(estado).body(new Dtos.Mensaje(texto));
    }
}