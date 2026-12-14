package cl.duoc.tutorvirtual.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/** Cambio de contraseña desde el perfil. */
@Data
public class PasswordDTO {

  @NotBlank(message = "Ingresa tu contraseña actual")
  private String passwordActual;

  @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
      message = "La contraseña debe tener mínimo 8 caracteres, con letras y números")
  private String nuevaPassword;
}
