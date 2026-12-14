package cl.duoc.tutorvirtual.backend.dtos;

import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Formato de TODOS los errores. Ej:
 * {"status": 400, "mensaje": "El RUT no es válido", "campos": {"rut": "El RUT no es válido"}}
 */
@Data
@AllArgsConstructor
public class ErrorDTO {

  private int status;
  private String mensaje;
  private Map<String, String> campos;

  public ErrorDTO(int status, String mensaje) {
    this(status, mensaje, new HashMap<>());
  }
}
