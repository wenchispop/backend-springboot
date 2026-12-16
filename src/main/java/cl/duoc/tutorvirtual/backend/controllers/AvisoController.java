package cl.duoc.tutorvirtual.backend.controllers;

import cl.duoc.tutorvirtual.backend.dtos.RespuestaDTO;
import cl.duoc.tutorvirtual.backend.models.Aviso;
import cl.duoc.tutorvirtual.backend.services.AvisoService;
import cl.duoc.tutorvirtual.backend.services.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Avisos masivos para los estudiantes.
 * GET: cualquier usuario con sesion. POST/DELETE: PROFESOR_GUIA y ADMIN (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/avisos")
public class AvisoController {

  private final AvisoService avisoService;
  private final UsuarioService usuarioService;

  public AvisoController(AvisoService avisoService, UsuarioService usuarioService) {
    this.avisoService = avisoService;
    this.usuarioService = usuarioService;
  }

  // Lista todos los avisos, el mas reciente primero
  @GetMapping
  public List<Aviso> listar() {
    return avisoService.listar();
  }

  // Publica un aviso nuevo a nombre del usuario conectado
  @PostMapping
  public Aviso publicar(Authentication auth, @Valid @RequestBody Aviso aviso) {
    return avisoService.publicar(aviso, usuarioService.buscarPorCorreo(auth.getName()));
  }

  // Borra un aviso (el profesor los suyos, el admin cualquiera)
  @DeleteMapping("/{id}")
  public RespuestaDTO eliminar(Authentication auth, @PathVariable Long id) {
    avisoService.eliminar(id, usuarioService.buscarPorCorreo(auth.getName()));
    return new RespuestaDTO("Aviso eliminado");
  }
}
