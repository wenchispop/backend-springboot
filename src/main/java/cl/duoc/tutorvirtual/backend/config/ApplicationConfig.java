package cl.duoc.tutorvirtual.backend.config;

import cl.duoc.tutorvirtual.backend.models.Usuario;
import cl.duoc.tutorvirtual.backend.repositories.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Objetos (beans) que Spring necesita para la seguridad. */
@Configuration
public class ApplicationConfig {

  /** Le enseña a Spring Security a buscar un usuario por su correo y saber su rol. */
  @Bean
  public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
    return correo -> {
      Usuario usuario = usuarioRepository.findByCorreo(correo)
          .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

      return User.builder()
          .username(usuario.getCorreo())
          .password(usuario.getPassword())
          .roles(usuario.getRol().name()) // queda como "ROLE_ADMIN", "ROLE_ESTUDIANTE"...
          .build();
    };
  }

  /** BCrypt: cifra las contraseñas. Desde un hash no se puede volver a la contraseña original. */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
