package cl.duoc.tutorvirtual.backend.enums;

/**
 * Los 4 roles del sistema.
 * Lo que puede hacer cada uno se define en SecurityConfig.
 */
public enum Rol {
  ESTUDIANTE,     // solo consulta el calendario
  PROFESOR_GUIA,  // puede modificar el calendario
  ADMIN,          // puede modificar el calendario y administrar usuarios
  VISITA          // solo mira (demostracion): no puede modificar nada, ni su perfil
}
