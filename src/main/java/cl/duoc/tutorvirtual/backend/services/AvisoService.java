package cl.duoc.tutorvirtual.backend.services;

import cl.duoc.tutorvirtual.backend.enums.Rol;
import cl.duoc.tutorvirtual.backend.exceptions.ErrorNegocioException;
import cl.duoc.tutorvirtual.backend.models.Aviso;
import cl.duoc.tutorvirtual.backend.models.Usuario;
import cl.duoc.tutorvirtual.backend.repositories.AvisoRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Reglas de los avisos masivos.
 *  - Publicar: profesor guia o administrador (ademas lo filtra SecurityConfig).
 *  - Eliminar: el profesor solo los suyos, el administrador cualquiera.
 */
@Service
public class AvisoService {

  private final AvisoRepository avisoRepository;

  public AvisoService(AvisoRepository avisoRepository) {
    this.avisoRepository = avisoRepository;
  }

  // Todos los avisos, el mas nuevo primero
  public List<Aviso> listar() {
    return avisoRepository.findAllByOrderByFechaDesc();
  }

  /** Guarda el aviso con el autor y la hora del servidor (no se confia en lo que mande la app). */
  public Aviso publicar(Aviso datos, Usuario autor) {
    Aviso aviso = new Aviso();
    aviso.setTitulo(datos.getTitulo().trim());
    aviso.setMensaje(datos.getMensaje().trim());
    aviso.setAutorNombre(autor.getNombre());
    aviso.setAutorCorreo(autor.getCorreo());
    aviso.setAutorRol(autor.getRol().name());
    // hora de Chile (por si el servidor esta en otra zona horaria)
    aviso.setFecha(LocalDateTime.now(ZoneId.of("America/Santiago")));
    return avisoRepository.save(aviso);
  }

  // Borra el aviso si el usuario es el autor o es admin
  public void eliminar(Long id, Usuario usuario) {
    Aviso aviso = avisoRepository.findById(id)
        .orElseThrow(() -> new ErrorNegocioException(HttpStatus.NOT_FOUND, "Aviso no encontrado"));
    boolean esAutor = usuario.getCorreo().equalsIgnoreCase(aviso.getAutorCorreo());
    if (!esAutor && usuario.getRol() != Rol.ADMIN) {
      throw new ErrorNegocioException(HttpStatus.FORBIDDEN, "Solo puedes eliminar tus propios avisos");
    }
    avisoRepository.delete(aviso);
  }
}
