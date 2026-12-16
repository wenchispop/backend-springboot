package cl.duoc.tutorvirtual.backend.controllers;

import cl.duoc.tutorvirtual.backend.dtos.LoginDTO;
import cl.duoc.tutorvirtual.backend.dtos.RecuperarDTO;
import cl.duoc.tutorvirtual.backend.dtos.RegistroDTO;
import cl.duoc.tutorvirtual.backend.dtos.RespuestaDTO;
import cl.duoc.tutorvirtual.backend.dtos.SesionDTO;
import cl.duoc.tutorvirtual.backend.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rutas publicas (no necesitan token).
 * @Valid revisa las anotaciones del DTO antes de entrar al metodo.
 */
@RestController
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  /** La app la usa para probar si el celular llega al notebook. */
  @GetMapping("/api/v1/salud")
  public RespuestaDTO salud() {
    return new RespuestaDTO("OK");
  }

  // POST /auth/iniciar-sesion: devuelve el token y el usuario
  @PostMapping("/api/v1/auth/iniciar-sesion")
  public SesionDTO iniciarSesion(@Valid @RequestBody LoginDTO datos) {
    return authService.iniciarSesion(datos);
  }

  // POST /auth/registro: crea una cuenta de estudiante
  @PostMapping("/api/v1/auth/registro")
  public SesionDTO registrar(@Valid @RequestBody RegistroDTO datos) {
    return authService.registrar(datos);
  }

  // POST /auth/recuperar: genera el codigo para cambiar la contrasena
  @PostMapping("/api/v1/auth/recuperar")
  public RespuestaDTO recuperar(@Valid @RequestBody RecuperarDTO datos) {
    return authService.solicitarCodigo(datos.getCorreo());
  }

  // POST /auth/restablecer: cambia la contrasena con el codigo
  @PostMapping("/api/v1/auth/restablecer")
  public RespuestaDTO restablecer(@Valid @RequestBody RecuperarDTO datos) {
    return authService.restablecer(datos);
  }
}
