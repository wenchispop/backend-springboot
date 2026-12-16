package cl.duoc.tutorvirtual.backend.dtos;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import cl.duoc.tutorvirtual.backend.models.Usuario;
import lombok.Data;

/**
 * Lo que la app recibe de un usuario.
 * No se devuelve la entidad Usuario directamente para no enviar nunca la contraseña.
 */
@Data
public class UsuarioDTO {

  private Long id;
  private String nombre;
  private String rut;
  private String correo;
  private Rol rol;
  private Asignatura asignatura;
  private String profesorGuia;

  /** Copia los datos publicos de la entidad al DTO. */
  public static UsuarioDTO desde(Usuario u) {
    UsuarioDTO dto = new UsuarioDTO();
    dto.setId(u.getId());
    dto.setNombre(u.getNombre());
    dto.setRut(u.getRut());
    dto.setCorreo(u.getCorreo());
    dto.setRol(u.getRol());
    dto.setAsignatura(u.getAsignatura());
    dto.setProfesorGuia(u.getProfesorGuia());
    return dto;
  }
}
