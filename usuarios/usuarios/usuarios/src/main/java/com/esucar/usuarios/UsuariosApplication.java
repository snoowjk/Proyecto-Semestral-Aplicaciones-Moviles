package com.esucar.usuarios;

import com.esucar.usuarios.model.Usuario;
import com.esucar.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class UsuariosApplication {

	public static void main(String[] args) {
		SpringApplication.run(UsuariosApplication.class, args);
	}

	// Encripta las contraseñas (nunca se guardan en texto plano)
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Crea el docente y el alumno de prueba la primera vez que se enciende el servicio
	@Bean
	CommandLineRunner docenteInicial(UsuarioRepository repo, PasswordEncoder encoder) {
		return args -> {
			// Docente de prueba
			if (!repo.existsByCorreo("docente@esucar.cl")) {
				repo.save(new Usuario("Carlos Rojas", "docente@esucar.cl",
						encoder.encode("Docente123"), "DOCENTE"));
			}
			// Alumno de prueba
			if (!repo.existsByCorreo("adriano@correo.cl")) {
				repo.save(new Usuario("Adriano", "adriano@correo.cl",
						encoder.encode("Clave1234"), "ESTUDIANTE"));
			}
		};
	}
}