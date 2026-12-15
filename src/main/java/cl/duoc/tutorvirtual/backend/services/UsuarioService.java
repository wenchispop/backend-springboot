package cl.duoc.tutorvirtual.backend.services;

import cl.duoc.tutorvirtual.backend.dtos.NuevoUsuarioDTO;
import cl.duoc.tutorvirtual.backend.dtos.PasswordDTO;
import cl.duoc.tutorvirtual.backend.dtos.PerfilDTO;
import cl.duoc.tutorvirtual.backend.dtos.UsuarioDTO;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import cl.duoc.tutorvirtual.backend.exceptions.ErrorNegocioException;
import cl.duoc.tutorvirtual.backend.models.Usuario;
import cl.duoc.tutorvirtual.backend.repositories.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Perfil del usuario conectado y administración de usuarios (ADMIN). */
@Service
public class UsuarioService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /** Busca al usuario por su correo (el correo viene dentro del token). */
  public Usuario buscarPorCorreo(String correo) {
    return usuarioRepository.findByCorreo(correo)
        .orElseThrow(() -> new ErrorNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
  }

  /** Modificar perfil: nombre, RUT y (solo estudiantes) asignatura y profesor guía. */
  public UsuarioDTO actualizarPerfil(String correo, PerfilDTO datos) {
    Usuario usuario = buscarPorCorreo(correo);
    String rut = RutValidador.limpiar(datos.getRut());

    if (!RutValidador.esValido(rut)) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "El dígito verificador del RUT no es válido");
    }
    // Si cambió el RUT, revisar que no lo tenga otra persona
    if (!rut.equals(usuario.getRut()) && usuarioRepository.existsByRut(rut)) {
      throw new ErrorNegocioException(HttpStatus.CONFLICT, "Ese RUT ya pertenece a otra cuenta");
    }

    if (usuario.getRol() == Rol.ESTUDIANTE) {
      if (datos.getAsignatura() == null) {
        throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Selecciona tu asignatura");
      }
      if (datos.getProfesorGuia() == null || datos.getProfesorGuia().isBlank()) {
        throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Indica el nombre de tu profesor guía");
      }
      usuario.setAsignatura(datos.getAsignatura());
      usuario.setProfesorGuia(datos.getProfesorGuia().trim());
    }

    usuario.setNombre(datos.getNombre().trim());
    usuario.setRut(rut);
    usuarioRepository.save(usuario);
    return UsuarioDTO.desde(usuario);
  }

  public void cambiarPassword(String correo, PasswordDTO datos) {
    Usuario usuario = buscarPorCorreo(correo);

    if (!passwordEncoder.matches(datos.getPasswordActual(), usuario.getPassword())) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta");
    }
    usuario.setPassword(passwordEncoder.encode(datos.getNuevaPassword()));
    usuarioRepository.save(usuario);
  }

  // ---------- Solo ADMIN ----------

  public List<UsuarioDTO> listar() {
    List<UsuarioDTO> lista = new ArrayList<>();
    for (Usuario u : usuarioRepository.findAll()) {
      lista.add(UsuarioDTO.desde(u));
    }
    return lista;
  }

  /** Crea una cuenta con cualquiera de los 4 roles (mismas reglas que el registro). */
  public UsuarioDTO crear(NuevoUsuarioDTO datos) {
    String correo = datos.getCorreo().trim().toLowerCase();
    String rut = RutValidador.limpiar(datos.getRut());

    if (!RutValidador.esValido(rut)) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "El dígito verificador del RUT no es válido");
    }
    if (usuarioRepository.existsByCorreo(correo)) {
      throw new ErrorNegocioException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
    }
    if (usuarioRepository.existsByRut(rut)) {
      throw new ErrorNegocioException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese RUT");
    }

    Usuario nuevo = new Usuario();
    nuevo.setNombre(datos.getNombre().trim());
    nuevo.setRut(rut);
    nuevo.setCorreo(correo);
    nuevo.setPassword(passwordEncoder.encode(datos.getPassword()));
    nuevo.setRol(datos.getRol());

    // Solo el estudiante tiene asignatura y profesor guía
    if (datos.getRol() == Rol.ESTUDIANTE) {
      if (datos.getAsignatura() == null) {
        throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Selecciona la asignatura del estudiante");
      }
      if (datos.getProfesorGuia() == null || datos.getProfesorGuia().isBlank()) {
        throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Indica el profesor guía del estudiante");
      }
      nuevo.setAsignatura(datos.getAsignatura());
      nuevo.setProfesorGuia(datos.getProfesorGuia().trim());
    }
    usuarioRepository.save(nuevo);
    return UsuarioDTO.desde(nuevo);
  }

  public UsuarioDTO cambiarRol(String correoAdmin, Long id, Rol nuevoRol) {
    Usuario usuario = usuarioRepository.findById(id)
        .orElseThrow(() -> new ErrorNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

    // Regla: el admin no se puede quitar su propio rol (el sistema quedaría sin administrador)
    if (usuario.getCorreo().equals(correoAdmin)) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol");
    }
    usuario.setRol(nuevoRol);
    usuarioRepository.save(usuario);
    return UsuarioDTO.desde(usuario);
  }

  public void eliminar(String correoAdmin, Long id) {
    Usuario usuario = usuarioRepository.findById(id)
        .orElseThrow(() -> new ErrorNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

    if (usuario.getCorreo().equals(correoAdmin)) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
    }
    usuarioRepository.delete(usuario);
  }
}
