package cl.duoc.tutorvirtual.backend.controllers;

import cl.duoc.tutorvirtual.backend.dtos.NuevoUsuarioDTO;
import cl.duoc.tutorvirtual.backend.dtos.PasswordDTO;
import cl.duoc.tutorvirtual.backend.dtos.PerfilDTO;
import cl.duoc.tutorvirtual.backend.dtos.RespuestaDTO;
import cl.duoc.tutorvirtual.backend.dtos.RolDTO;
import cl.duoc.tutorvirtual.backend.dtos.UsuarioDTO;
import cl.duoc.tutorvirtual.backend.services.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rutas de usuarios. Todas necesitan token.
 * "Authentication auth" lo llena Spring con el usuario del token; auth.getName() es su correo.
 */
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  // ---------- Mi perfil (cualquier usuario con sesion) ----------

  // GET /me: perfil del usuario conectado
  @GetMapping("/me")
  public UsuarioDTO miPerfil(Authentication auth) {
    return UsuarioDTO.desde(usuarioService.buscarPorCorreo(auth.getName()));
  }

  // PUT /me: guarda el perfil propio
  @PutMapping("/me")
  public UsuarioDTO actualizarPerfil(Authentication auth, @Valid @RequestBody PerfilDTO datos) {
    return usuarioService.actualizarPerfil(auth.getName(), datos);
  }

  // PUT /me/password: cambia la contrasena propia
  @PutMapping("/me/password")
  public RespuestaDTO cambiarPassword(Authentication auth, @Valid @RequestBody PasswordDTO datos) {
    usuarioService.cambiarPassword(auth.getName(), datos);
    return new RespuestaDTO("Contraseña actualizada");
  }

  // ---------- Administracion (solo ADMIN, ver SecurityConfig) ----------

  // GET: lista de usuarios (solo admin)
  @GetMapping
  public List<UsuarioDTO> listar() {
    return usuarioService.listar();
  }

  /** El ADMIN crea una cuenta con el rol que elija (201 Created). */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UsuarioDTO crear(@Valid @RequestBody NuevoUsuarioDTO datos) {
    return usuarioService.crear(datos);
  }

  // PUT /{id}/rol: cambia el rol de un usuario (solo admin)
  @PutMapping("/{id}/rol")
  public UsuarioDTO cambiarRol(Authentication auth, @PathVariable Long id, @Valid @RequestBody RolDTO datos) {
    return usuarioService.cambiarRol(auth.getName(), id, datos.getRol());
  }

  // DELETE /{id}: borra un usuario (solo admin)
  @DeleteMapping("/{id}")
  public RespuestaDTO eliminar(Authentication auth, @PathVariable Long id) {
    usuarioService.eliminar(auth.getName(), id);
    return new RespuestaDTO("Usuario eliminado");
  }
}
