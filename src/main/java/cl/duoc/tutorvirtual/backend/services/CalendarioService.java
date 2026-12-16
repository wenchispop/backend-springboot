package cl.duoc.tutorvirtual.backend.services;

import cl.duoc.tutorvirtual.backend.exceptions.ErrorNegocioException;
import cl.duoc.tutorvirtual.backend.models.EventoCalendario;
import cl.duoc.tutorvirtual.backend.repositories.EventoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** CRUD del calendario academico. */
@Service
public class CalendarioService {

  private final EventoRepository eventoRepository;

  public CalendarioService(EventoRepository eventoRepository) {
    this.eventoRepository = eventoRepository;
  }

  // Todas las actividades ordenadas por fecha de inicio
  public List<EventoCalendario> listar() {
    return eventoRepository.findAllByOrderByFechaInicioAsc();
  }

  /** Crear (id null) o actualizar (id existente). */
  public EventoCalendario guardar(Long id, EventoCalendario datos, String nombreUsuario) {
    if (datos.getFechaFin().isBefore(datos.getFechaInicio())) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST,
          "La fecha de término no puede ser anterior a la de inicio");
    }
    if (id != null && !eventoRepository.existsById(id)) {
      throw new ErrorNegocioException(HttpStatus.NOT_FOUND, "Actividad no encontrada");
    }
    datos.setId(id);
    datos.setActualizadoPor(nombreUsuario);
    return eventoRepository.save(datos); // save() hace INSERT si el id es null y UPDATE si no
  }

  // Borra la actividad o responde 404 si no existe
  public void eliminar(Long id) {
    if (!eventoRepository.existsById(id)) {
      throw new ErrorNegocioException(HttpStatus.NOT_FOUND, "Actividad no encontrada");
    }
    eventoRepository.deleteById(id);
  }
}
