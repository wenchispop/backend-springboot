package cl.duoc.tutorvirtual.backend.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Error "esperado" de las reglas del negocio. Ej: correo repetido, contraseña incorrecta.
 * Lleva el código HTTP que se le devolverá a la app (400, 401, 404, 409...).
 */
@Getter
public class ErrorNegocioException extends RuntimeException {

  private final HttpStatus status;

  public ErrorNegocioException(HttpStatus status, String mensaje) {
    super(mensaje);
    this.status = status;
  }
}
