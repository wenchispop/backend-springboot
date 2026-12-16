package cl.duoc.tutorvirtual.backend.dtos;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Datos del formulario de registro.
 * Las anotaciones (@NotBlank, @Email...) validan el JSON antes de llegar al servicio.
 */
@Data
public class RegistroDTO {

  @NotBlank(message = "El nombre es obligatorio")
  @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
  private String nombre;

  @NotBlank(message = "El RUT es obligatorio")
  private String rut;

  @NotBlank(message = "El correo es obligatorio")
  @Email(message = "Correo no válido")
  private String correo;

  // Minimo 8 caracteres, con al menos una letra y un numero
  @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
      message = "La contraseña debe tener mínimo 8 caracteres, con letras y números")
  private String password;

  @NotNull(message = "Selecciona tu asignatura")
  private Asignatura asignatura;

  @NotBlank(message = "Indica el nombre de tu profesor guía")
  private String profesorGuia;
}
