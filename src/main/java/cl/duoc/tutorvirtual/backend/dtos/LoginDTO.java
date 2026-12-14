package cl.duoc.tutorvirtual.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** JSON que manda la app para iniciar sesión: {"correo": "...", "password": "..."} */
@Data
public class LoginDTO {

  @NotBlank(message = "El correo es obligatorio")
  @Email(message = "Correo no válido")
  private String correo;

  @NotBlank(message = "La contraseña es obligatoria")
  private String password;
}
