package cl.duoc.tutorvirtual.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Recuperación de contraseña. Se usa en los dos pasos:
 *  1) /recuperar   -> solo se envía el correo.
 *  2) /restablecer -> correo + código de 6 dígitos + nueva contraseña.
 */
@Data
public class RecuperarDTO {

  @NotBlank(message = "El correo es obligatorio")
  @Email(message = "Correo no válido")
  private String correo;

  private String codigo;
  private String nuevaPassword;
}
