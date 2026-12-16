package cl.duoc.tutorvirtual.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Respuesta del login y del registro: el token JWT + los datos del usuario.
 * La app guarda el token y lo envia en cada peticion siguiente.
 */
@Data
@AllArgsConstructor
public class SesionDTO {

  private String token;
  private UsuarioDTO usuario;
}
