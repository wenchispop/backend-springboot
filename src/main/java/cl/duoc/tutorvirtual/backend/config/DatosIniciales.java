package cl.duoc.tutorvirtual.backend.config;

import cl.duoc.tutorvirtual.backend.enums.Asignatura;
import cl.duoc.tutorvirtual.backend.enums.CategoriaEvento;
import cl.duoc.tutorvirtual.backend.enums.Rol;
import cl.duoc.tutorvirtual.backend.models.Aviso;
import cl.duoc.tutorvirtual.backend.models.EventoCalendario;
import cl.duoc.tutorvirtual.backend.models.Usuario;
import cl.duoc.tutorvirtual.backend.repositories.AvisoRepository;
import cl.duoc.tutorvirtual.backend.repositories.EventoRepository;
import cl.duoc.tutorvirtual.backend.repositories.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta una vez al iniciar el backend.
 * Si la base de datos esta vacia, crea un usuario de cada rol (incluida la cuenta "visita" para demos) y el calendario 2026 de ESUCAR.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

  private final UsuarioRepository usuarioRepository;
  private final EventoRepository eventoRepository;
  private final AvisoRepository avisoRepository;
  private final PasswordEncoder passwordEncoder;

  public DatosIniciales(UsuarioRepository usuarioRepository, EventoRepository eventoRepository,
                        AvisoRepository avisoRepository, PasswordEncoder passwordEncoder) {
    this.usuarioRepository = usuarioRepository;
    this.eventoRepository = eventoRepository;
    this.avisoRepository = avisoRepository;
    this.passwordEncoder = passwordEncoder;
  }

  // Se ejecuta al arrancar: crea los datos solo si las tablas estan vacias
  @Override
  public void run(String... args) {
    if (usuarioRepository.count() == 0) {
      crearUsuario("Jefatura de Estudios", "11111111-1", "admin@esucar.cl", "Admin2026", Rol.ADMIN, null, null);
      crearUsuario("Carlos Profesor", "17654321-3", "profesor@esucar.cl", "Profe2026", Rol.PROFESOR_GUIA, null, null);
      crearUsuario("Ana Estudiante", "19876543-0", "estudiante@esucar.cl", "Alumno2026", Rol.ESTUDIANTE,
          Asignatura.TT1, "Carlos Profesor");
      crearUsuario("Visita Demo", "12345678-5", "visita@esucar.cl", "Visita2026", Rol.VISITA, null, null);
    }
    if (eventoRepository.count() == 0) {
      crearCalendario();
    }
    // Aviso de ejemplo para que el inicio del estudiante no parta vacio
    if (avisoRepository.count() == 0) {
      Aviso aviso = new Aviso();
      aviso.setTitulo("Bienvenida a Trabajo de Título");
      aviso.setMensaje("Revisen el material adjunto en sus hitos y usen la conversación de cada hito "
          + "para contar sus avances o dejar sus dudas al profesor guía.");
      aviso.setAutorNombre("Carlos Profesor");
      aviso.setAutorCorreo("profesor@esucar.cl");
      aviso.setAutorRol("PROFESOR_GUIA");
      aviso.setFecha(LocalDateTime.now(ZoneId.of("America/Santiago")));
      avisoRepository.save(aviso);
    }
  }

  // Guarda un usuario con la contrasena encriptada
  private void crearUsuario(String nombre, String rut, String correo, String password, Rol rol,
                            Asignatura asignatura, String profesorGuia) {
    Usuario u = new Usuario();
    u.setNombre(nombre);
    u.setRut(rut);
    u.setCorreo(correo);
    u.setPassword(passwordEncoder.encode(password));
    u.setRol(rol);
    u.setAsignatura(asignatura);
    u.setProfesorGuia(profesorGuia);
    usuarioRepository.save(u);
  }

  /** Transcripcion del PDF "Calendario de Actividades Academicas Año 2026" de ESUCAR. */
  private void crearCalendario() {
    evento("Ingreso de alumnos promoción", CategoriaEvento.ACADEMICO, "2026-01-05", "2026-01-05", null);
    evento("Periodo de Diagnóstico, Nivelación y Acompañamiento Bienio 2025-2026", CategoriaEvento.ACADEMICO, "2026-01-05", "2026-01-30", null);
    evento("Presentación de instructivos y plan de estudio", CategoriaEvento.ACADEMICO, "2026-01-05", "2026-01-30", "Según disponibilidad de escuadrón");
    evento("Actividad Académica y de Bienvenida a Docentes", CategoriaEvento.DOCENTE, "2026-03-02", "2026-03-02", null);
    evento("Actividad Académica y de Bienvenida a Docentes", CategoriaEvento.DOCENTE, "2026-07-24", "2026-07-24", null);
    evento("Capacitación Docente Trabajo de Título (Metodólogos y Tutores)", CategoriaEvento.DOCENTE, "2026-03-03", "2026-03-03", null);
    evento("Capacitación Docente Trabajo de Título (Metodólogos y Tutores)", CategoriaEvento.DOCENTE, "2026-07-24", "2026-07-24", null);
    evento("Primer Semestre Académico", CategoriaEvento.ACADEMICO, "2026-03-04", "2026-07-17", null);
    evento("Segundo Semestre Académico", CategoriaEvento.ACADEMICO, "2026-07-27", "2026-12-11", null);
    evento("Periodo de Clases en Aula (1er semestre)", CategoriaEvento.ACADEMICO, "2026-03-04", "2026-06-19", null);
    evento("Periodo de Clases en Aula (2º semestre)", CategoriaEvento.ACADEMICO, "2026-07-27", "2026-11-27", null);
    evento("Plan de Acompañamiento en aula (1er semestre)", CategoriaEvento.ACADEMICO, "2026-03-23", "2026-06-26", null);
    evento("Plan de Acompañamiento en aula (2º semestre)", CategoriaEvento.ACADEMICO, "2026-08-10", "2026-10-16", null);
    evento("Término Semestre Académico", CategoriaEvento.ACADEMICO, "2026-07-23", "2026-07-23", null);
    evento("Término Semestre Académico", CategoriaEvento.ACADEMICO, "2026-12-17", "2026-12-17", null);
    evento("Práctica Policial Profesional (1er semestre)", CategoriaEvento.PRACTICA, "2026-03-09", "2026-07-17", null);
    evento("Práctica Policial Profesional (2º semestre)", CategoriaEvento.PRACTICA, "2026-07-27", "2026-11-13", null);
    evento("Consejo General de Profesores", CategoriaEvento.DOCENTE, "2026-03-10", "2026-03-10", null);
    evento("Consejo General de Profesores", CategoriaEvento.DOCENTE, "2026-08-05", "2026-08-05", null);
    evento("Evaluación Desempeño Docente", CategoriaEvento.DOCENTE, "2026-07-06", "2026-07-08", null);
    evento("Evaluación Desempeño Docente", CategoriaEvento.DOCENTE, "2026-10-26", "2026-10-30", null);
    evento("Aplicación Evaluación Diagnóstica", CategoriaEvento.EVALUACION, "2026-03-09", "2026-03-13", null);
    evento("Aplicación Evaluación Diagnóstica", CategoriaEvento.EVALUACION, "2026-07-27", "2026-07-31", null);
    evento("Aplicación Evaluaciones Parciales", CategoriaEvento.EVALUACION, "2026-04-06", "2026-04-17", null);
    evento("Aplicación Evaluaciones Parciales", CategoriaEvento.EVALUACION, "2026-05-18", "2026-05-29", null);
    evento("Aplicación Evaluaciones Parciales", CategoriaEvento.EVALUACION, "2026-08-10", "2026-08-21", null);
    evento("Aplicación Evaluaciones Parciales", CategoriaEvento.EVALUACION, "2026-10-19", "2026-10-30", null);
    evento("Estado de Avance Trabajos de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-04-24", "2026-04-24", null);
    evento("Estado de Avance Trabajos de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-05-29", "2026-05-29", null);
    evento("Estado de Avance Trabajos de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-08-28", "2026-08-28", null);
    evento("Estado de Avance Trabajos de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-10-02", "2026-10-02", null);
    evento("Exámenes Semestrales", CategoriaEvento.EVALUACION, "2026-07-06", "2026-07-17", null);
    evento("Exámenes Semestrales", CategoriaEvento.EVALUACION, "2026-12-07", "2026-12-11", null);
    evento("Exámenes de Repetición", CategoriaEvento.EVALUACION, "2026-07-20", "2026-07-23", null);
    evento("Exámenes de Repetición", CategoriaEvento.EVALUACION, "2026-12-14", "2026-12-17", null);
    evento("Informe Final Trabajo de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-06-19", "2026-06-19", null);
    evento("Informe Final Trabajo de Título I y II", CategoriaEvento.TRABAJO_TITULO, "2026-11-06", "2026-11-06", null);
    evento("Entrega de Temas Trabajo de Título II a Jefatura de Estudio", CategoriaEvento.TRABAJO_TITULO, "2026-07-06", "2026-07-08", null);
    evento("Entrega de Temas Trabajo de Título II a Jefatura de Estudio", CategoriaEvento.TRABAJO_TITULO, "2026-12-07", "2026-12-11", null);
    evento("Resultado de validación del tema a investigar", CategoriaEvento.TRABAJO_TITULO, "2026-07-11", "2026-07-11", null);
    evento("Resultado de validación del tema a investigar", CategoriaEvento.TRABAJO_TITULO, "2026-12-18", "2026-12-18", null);
    evento("Defensas solemnes Trabajo de Título II", CategoriaEvento.TRABAJO_TITULO, "2026-11-16", "2026-11-20", null);
    evento("Repetición Defensas Solemnes Trabajos de Título", CategoriaEvento.TRABAJO_TITULO, "2026-11-22", "2026-11-26", null);
    evento("Receso académico", CategoriaEvento.RECESO, "2026-06-22", "2026-07-03", null);
    evento("Receso académico", CategoriaEvento.RECESO, "2026-09-09", "2026-09-24", "Contingencia - fiestas patrias");
    evento("Cierre Académico", CategoriaEvento.ACADEMICO, "2026-07-24", "2026-07-24", null);
    evento("Cierre Académico", CategoriaEvento.ACADEMICO, "2026-12-17", "2026-12-17", null);
  }

  // Guarda una actividad del calendario (fechas en texto "2026-04-24")
  private void evento(String titulo, CategoriaEvento categoria, String inicio, String fin, String descripcion) {
    EventoCalendario e = new EventoCalendario();
    e.setTitulo(titulo);
    e.setCategoria(categoria);
    e.setFechaInicio(LocalDate.parse(inicio));
    e.setFechaFin(LocalDate.parse(fin));
    e.setDescripcion(descripcion);
    e.setActualizadoPor("Calendario oficial ESUCAR");
    eventoRepository.save(e);
  }
}
