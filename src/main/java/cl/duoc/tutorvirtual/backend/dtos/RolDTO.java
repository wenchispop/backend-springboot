package cl.duoc.tutorvirtual.backend.dtos;

import cl.duoc.tutorvirtual.backend.enums.Rol;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** El administrador envia {"rol": "PROFESOR_GUIA"} para cambiar el rol de un usuario. */
@Data
public class RolDTO {

  @NotNull(message = "El rol es obligatorio")
  private Rol rol;
}
