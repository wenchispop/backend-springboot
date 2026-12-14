package cl.duoc.tutorvirtual.backend.repositories;

import cl.duoc.tutorvirtual.backend.models.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla usuarios.
 * JpaRepository ya trae save, findById, findAll, delete...
 * Los métodos de abajo Spring los crea solo, leyendo su nombre.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Optional<Usuario> findByCorreo(String correo);

  boolean existsByCorreo(String correo);

  boolean existsByRut(String rut);
}
