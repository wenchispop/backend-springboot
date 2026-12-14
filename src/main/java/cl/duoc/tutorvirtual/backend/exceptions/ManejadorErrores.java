package cl.duoc.tutorvirtual.backend.exceptions;

import cl.duoc.tutorvirtual.backend.dtos.ErrorDTO;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Atrapa los errores de todos los controladores y los convierte en un JSON ErrorDTO.
 * Así la app siempre recibe un "mensaje" que puede mostrar al usuario.
 */
@RestControllerAdvice
public class ManejadorErrores {

  /** Errores de negocio lanzados por los servicios. */
  @ExceptionHandler(ErrorNegocioException.class)
  public ResponseEntity<ErrorDTO> errorNegocio(ErrorNegocioException e) {
    ErrorDTO error = new ErrorDTO(e.getStatus().value(), e.getMessage());
    return ResponseEntity.status(e.getStatus()).body(error);
  }

  /** Errores de validación (@NotBlank, @Email, @Pattern...): se informa el error de cada campo. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorDTO> errorValidacion(MethodArgumentNotValidException e) {
    Map<String, String> campos = new HashMap<>();
    e.getBindingResult().getFieldErrors()
        .forEach(campo -> campos.put(campo.getField(), campo.getDefaultMessage()));

    // El mensaje principal es el primer error encontrado
    String mensaje = campos.isEmpty() ? "Datos inválidos" : campos.values().iterator().next();
    return ResponseEntity.badRequest().body(new ErrorDTO(400, mensaje, campos));
  }
}
