package cl.duoc.tutorvirtual.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Respuesta simple con un mensaje. Ej: {"mensaje": "Actividad eliminada"}.
 * codigoDemo solo se llena al recuperar la contraseña (ver UsuarioService).
 */
@Data
@AllArgsConstructor
public class RespuestaDTO {

  private String mensaje;
  private String codigoDemo;

  public RespuestaDTO(String mensaje) {
    this.mensaje = mensaje;
  }
}
