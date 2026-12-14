package cl.duoc.tutorvirtual.backend.repositories;

import cl.duoc.tutorvirtual.backend.models.EventoCalendario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla eventos del calendario. */
public interface EventoRepository extends JpaRepository<EventoCalendario, Long> {

  // SELECT * FROM eventos ORDER BY fecha_inicio
  List<EventoCalendario> findAllByOrderByFechaInicioAsc();
}
