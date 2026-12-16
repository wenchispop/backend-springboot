package cl.duoc.tutorvirtual.backend.services;

import cl.duoc.tutorvirtual.backend.dtos.LoginDTO;
import cl.duoc.tutorvirtual.backend.dtos.RecuperarDTO;
import cl.duoc.tutorvirtual.backend.dtos.RegistroDTO;
import cl.duoc.tutorvirtual.backend.dtos.RespuestaDTO;
import cl.duoc.tutorvirtual.backend.dtos.SesionDTO;
import cl.duoc.tutorvirtual.backend.dtos.UsuarioDTO;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import cl.duoc.tutorvirtual.backend.exceptions.ErrorNegocioException;
import cl.duoc.tutorvirtual.backend.models.Usuario;
import cl.duoc.tutorvirtual.backend.repositories.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.Random;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Inicio de sesion, registro y recuperacion de contraseña. */
@Service
public class AuthService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                     JwtService jwtService) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  /** Revisa correo y contraseña. Si estan bien, entrega un token. */
  public SesionDTO iniciarSesion(LoginDTO datos) {
    Usuario usuario = usuarioRepository.findByCorreo(datos.getCorreo().trim().toLowerCase()).orElse(null);

    // passwordEncoder.matches compara la contraseña escrita con el hash guardado
    if (usuario == null || !passwordEncoder.matches(datos.getPassword(), usuario.getPassword())) {
      // Mismo mensaje en ambos casos: asi no se revela que correos existen
      throw new ErrorNegocioException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
    }
    return crearSesion(usuario);
  }

  /** El registro publico siempre crea ESTUDIANTES. Los roles docentes los asigna el ADMIN. */
  public SesionDTO registrar(RegistroDTO datos) {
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
    nuevo.setRol(Rol.ESTUDIANTE);
    nuevo.setAsignatura(datos.getAsignatura());
    nuevo.setProfesorGuia(datos.getProfesorGuia().trim());
    usuarioRepository.save(nuevo);

    // Despues de registrarse queda con la sesion iniciada
    return crearSesion(nuevo);
  }

  /**
   * Paso 1: genera un codigo de 6 digitos que dura 15 minutos.
   * Como el proyecto no tiene servidor de correo, el codigo se devuelve en la respuesta
   * (campo codigoDemo) para poder probarlo. En un sistema real se enviaria por email.
   */
  public RespuestaDTO solicitarCodigo(String correo) {
    Usuario usuario = usuarioRepository.findByCorreo(correo.trim().toLowerCase()).orElse(null);
    String mensaje = "Si el correo está registrado, se generó un código válido por 15 minutos.";

    if (usuario == null) {
      return new RespuestaDTO(mensaje);
    }

    String codigo = String.format("%06d", new Random().nextInt(1000000));
    usuario.setCodigoRecuperacion(passwordEncoder.encode(codigo)); // se guarda cifrado, igual que una contraseña
    usuario.setCodigoExpira(LocalDateTime.now().plusMinutes(15));
    usuarioRepository.save(usuario);

    return new RespuestaDTO(mensaje, codigo);
  }

  /** Paso 2: si el codigo es correcto y no vencio, se cambia la contraseña. */
  public RespuestaDTO restablecer(RecuperarDTO datos) {
    if (datos.getCodigo() == null || !datos.getCodigo().matches("[0-9]{6}")) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "El código tiene 6 dígitos");
    }
    if (datos.getNuevaPassword() == null || !datos.getNuevaPassword().matches("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$")) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST,
          "La contraseña debe tener mínimo 8 caracteres, con letras y números");
    }

    Usuario usuario = usuarioRepository.findByCorreo(datos.getCorreo().trim().toLowerCase()).orElse(null);
    boolean codigoCorrecto = usuario != null
        && usuario.getCodigoRecuperacion() != null
        && usuario.getCodigoExpira().isAfter(LocalDateTime.now())
        && passwordEncoder.matches(datos.getCodigo(), usuario.getCodigoRecuperacion());

    if (!codigoCorrecto) {
      throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Código inválido o expirado");
    }

    usuario.setPassword(passwordEncoder.encode(datos.getNuevaPassword()));
    usuario.setCodigoRecuperacion(null); // el codigo sirve una sola vez
    usuario.setCodigoExpira(null);
    usuarioRepository.save(usuario);
    return new RespuestaDTO("Contraseña actualizada. Ya puedes iniciar sesión.");
  }

  // Genera el token JWT y lo junta con los datos del usuario
  private SesionDTO crearSesion(Usuario usuario) {
    String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol().name());
    return new SesionDTO(token, UsuarioDTO.desde(usuario));
  }
}
