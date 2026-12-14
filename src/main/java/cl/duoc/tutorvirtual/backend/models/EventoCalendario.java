package cl.duoc.tutorvirtual.backend.models;

import cl.duoc.tutorvirtual.backend.enums.CategoriaEvento;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

/**
 * Tabla "eventos": cada actividad del calendario académico.
 * Esta misma clase se recibe y se envía como JSON a la app.
 */
@Entity
@Table(name = "eventos")
@Data
public class EventoCalendario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El nombre de la actividad es obligatorio")
  @Size(max = 120, message = "Máximo 120 caracteres")
  private String titulo;

  @Size(max = 300, message = "Máximo 300 caracteres")
  private String descripcion;

  @NotNull(message = "La fecha de inicio es obligatoria")
  private LocalDate fechaInicio;

  @NotNull(message = "La fecha de término es obligatoria")
  private LocalDate fechaFin;

  @NotNull(message = "El tipo de actividad es obligatorio")
  @Enumerated(EnumType.STRING)
  private CategoriaEvento categoria;

  // Nombre del último usuario que la modificó
  private String actualizadoPor;
}
