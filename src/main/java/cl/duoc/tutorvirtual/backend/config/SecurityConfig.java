package cl.duoc.tutorvirtual.backend.config;

import cl.duoc.tutorvirtual.backend.filters.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Aqui se decide QUIEN puede usar CADA ruta.
 *
 *  Ruta                        | Quien
 *  ----------------------------|---------------------------------------------
 *  /api/v1/auth/**             | cualquiera (login, registro, recuperar clave)
 *  /api/v1/salud               | cualquiera (para probar la conexion)
 *  /api/v1/status y /          | cualquiera (monitores como UptimeRobot, GET o HEAD)
 *  GET /api/v1/calendario      | cualquier usuario con sesion
 *  POST/PUT/DELETE calendario  | PROFESOR_GUIA, ADMIN
 *  GET /api/v1/avisos          | cualquier usuario con sesion
 *  POST/DELETE avisos          | PROFESOR_GUIA, ADMIN (mensajes masivos)
 *  GET /api/v1/usuarios/me     | cualquier usuario con sesion (ver su perfil)
 *  PUT /api/v1/usuarios/me/**  | ESTUDIANTE, PROFESOR_GUIA, ADMIN (la VISITA no modifica nada)
 *  /api/v1/usuarios/**         | solo ADMIN
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtFilter jwtFilter;

  public SecurityConfig(JwtFilter jwtFilter) {
    this.jwtFilter = jwtFilter;
  }

  // Reglas de seguridad: que rutas son publicas y que rol necesita cada una
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http
        // La app no usa formularios web ni cookies, por eso se desactiva CSRF
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/v1/auth/**", "/api/v1/salud", "/api/v1/status", "/", "/error",
                "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/v1/calendario/**").authenticated()
            .requestMatchers("/api/v1/calendario/**").hasAnyRole("PROFESOR_GUIA", "ADMIN")
            // Avisos masivos: todos los leen, solo los docentes los publican o borran
            .requestMatchers(HttpMethod.GET, "/api/v1/avisos/**").authenticated()
            .requestMatchers("/api/v1/avisos/**").hasAnyRole("PROFESOR_GUIA", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/usuarios/me").authenticated()
            .requestMatchers("/api/v1/usuarios/me", "/api/v1/usuarios/me/**")
                .hasAnyRole("ESTUDIANTE", "PROFESOR_GUIA", "ADMIN")
            .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        // Sin sesiones en el servidor: cada peticion se identifica con su token
        .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(error -> error
            // 401: no mando token o el token vencio -> la app vuelve al login
            .authenticationEntryPoint((req, res, e) -> {
              res.setStatus(401);
              res.setContentType("application/json;charset=UTF-8");
              res.getWriter().write("{\"status\":401,\"mensaje\":\"Debes iniciar sesion\"}");
            })
            // 403: tiene sesion, pero su rol no tiene permiso
            .accessDeniedHandler((req, res, e) -> {
              res.setStatus(403);
              res.setContentType("application/json;charset=UTF-8");
              res.getWriter().write("{\"status\":403,\"mensaje\":\"Tu rol no tiene permiso para esta accion\"}");
            })
        )
        // Nuestro filtro JWT se ejecuta antes que el de Spring
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
