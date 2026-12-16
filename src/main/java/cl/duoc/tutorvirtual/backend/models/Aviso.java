package cl.duoc.tutorvirtual.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Tabla "avisos": mensajes masivos que un profesor o el administrador
 * publica para todos los estudiantes. La app los muestra en la pantalla de inicio.
 */
@Entity
@Table(name = "avisos")
@Data
public class Aviso {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Lo escribe el docente (se valida con @Valid en el controlador)
  @NotBlank(message = "El título del aviso es obligatorio")
  @Size(min = 5, max = 80, message = "El título debe tener entre 5 y 80 caracteres")
  private String titulo;

  @NotBlank(message = "El mensaje es obligatorio")
  @Size(min = 10, max = 500, message = "El mensaje debe tener entre 10 y 500 caracteres")
  @Column(length = 500)
  private String mensaje;

  // Estos datos los completa el servidor, no la app
  private String autorNombre;
  private String autorCorreo;
  private String autorRol;
  private LocalDateTime fecha;
}
