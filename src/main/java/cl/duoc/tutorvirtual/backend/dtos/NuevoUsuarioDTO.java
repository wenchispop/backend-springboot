package cl.duoc.tutorvirtual.backend.dtos;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Formulario del ADMIN para crear una cuenta con cualquier rol.
 * A diferencia del registro público (que siempre crea ESTUDIANTES), aquí se elige el rol.
 * Asignatura y profesor guía solo se exigen si el rol es ESTUDIANTE (lo revisa UsuarioService).
 */
@Data
public class NuevoUsuarioDTO {

  @NotBlank(message = "El nombre es obligatorio")
  @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
  private String nombre;

  @NotBlank(message = "El RUT es obligatorio")
  private String rut;

  @NotBlank(message = "El correo es obligatorio")
  @Email(message = "Correo no válido")
  private String correo;

  @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
      message = "La contraseña debe tener mínimo 8 caracteres, con letras y números")
  private String password;

  @NotNull(message = "Selecciona el rol")
  private Rol rol;

  private Asignatura asignatura;

  private String profesorGuia;
}
