package cl.duoc.tutorvirtual.backend.models;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Tabla "usuarios" de la base de datos.
 * @Entity le dice a JPA que esta clase es una tabla y cada atributo una columna.
 */
@Entity
@Table(name = "usuarios")
@Data // Lombok crea los getters y setters automaticamente
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY) // el id lo genera la base de datos (1, 2, 3...)
  private Long id;

  private String nombre;

  @Column(unique = true)
  private String rut;

  @Column(unique = true)
  private String correo;

  // Nunca se guarda la contraseña real, solo su "hash" (texto cifrado con BCrypt)
  private String password;

  @Enumerated(EnumType.STRING) // se guarda como texto: "ESTUDIANTE", "ADMIN"...
  private Rol rol;

  // Estos dos datos solo los usan los estudiantes
  @Enumerated(EnumType.STRING)
  private Asignatura asignatura;
  private String profesorGuia;

  // Recuperacion de contraseña: codigo de 6 digitos (cifrado) y hasta cuando sirve
  private String codigoRecuperacion;
  private LocalDateTime codigoExpira;
}
