package cl.duoc.tutorvirtual.backend.repositories;

import cl.duoc.tutorvirtual.backend.models.Aviso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla avisos. */
public interface AvisoRepository extends JpaRepository<Aviso, Long> {

  // SELECT * FROM avisos ORDER BY fecha DESC (el mas nuevo primero)
  List<Aviso> findAllByOrderByFechaDesc();
}
