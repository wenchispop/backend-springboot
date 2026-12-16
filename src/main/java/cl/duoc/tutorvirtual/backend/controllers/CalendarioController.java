package cl.duoc.tutorvirtual.backend.controllers;

import cl.duoc.tutorvirtual.backend.dtos.RespuestaDTO;
import cl.duoc.tutorvirtual.backend.models.EventoCalendario;
import cl.duoc.tutorvirtual.backend.services.CalendarioService;
import cl.duoc.tutorvirtual.backend.services.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD del calendario academico.
 * GET: cualquier usuario con sesion. POST/PUT/DELETE: solo docentes (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/calendario")
public class CalendarioController {

  private final CalendarioService calendarioService;
  private final UsuarioService usuarioService;

  public CalendarioController(CalendarioService calendarioService, UsuarioService usuarioService) {
    this.calendarioService = calendarioService;
    this.usuarioService = usuarioService;
  }

  // GET: todas las actividades ordenadas por fecha
  @GetMapping
  public List<EventoCalendario> listar() {
    return calendarioService.listar();
  }

  // POST: crea una actividad
  @PostMapping
  public EventoCalendario crear(Authentication auth, @Valid @RequestBody EventoCalendario evento) {
    return calendarioService.guardar(null, evento, nombreDe(auth));
  }

  // PUT: edita una actividad
  @PutMapping("/{id}")
  public EventoCalendario actualizar(Authentication auth, @PathVariable Long id,
                                     @Valid @RequestBody EventoCalendario evento) {
    return calendarioService.guardar(id, evento, nombreDe(auth));
  }

  // DELETE: borra una actividad
  @DeleteMapping("/{id}")
  public RespuestaDTO eliminar(@PathVariable Long id) {
    calendarioService.eliminar(id);
    return new RespuestaDTO("Actividad eliminada");
  }

  /** Nombre del usuario conectado, para guardar quien modifico la actividad. */
  private String nombreDe(Authentication auth) {
    return usuarioService.buscarPorCorreo(auth.getName()).getNombre();
  }
}
