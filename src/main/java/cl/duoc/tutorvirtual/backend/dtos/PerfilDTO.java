package cl.duoc.tutorvirtual.backend.dtos;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Datos que el usuario puede cambiar en "Mi perfil". El correo y el rol no se cambian aqui. */
@Data
public class PerfilDTO {

  @NotBlank(message = "El nombre es obligatorio")
  @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
  private String nombre;

  @NotBlank(message = "El RUT es obligatorio")
  private String rut;

  private Asignatura asignatura;   // solo estudiantes
  private String profesorGuia;     // solo estudiantes
}
