package cl.duoc.tutorvirtual.backend.filters;

import cl.duoc.tutorvirtual.backend.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Se ejecuta ANTES de cada peticion.
 * Si trae un token valido, le dice a Spring Security quien es el usuario y que rol tiene.
 * Si no trae token (o es invalido) no hace nada: SecurityConfig decide si se permite o no.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;

  public JwtFilter(JwtService jwtService, UserDetailsService userDetailsService) {
    this.jwtService = jwtService;
    this.userDetailsService = userDetailsService;
  }

  // Se ejecuta en cada peticion: si trae un token valido, identifica al usuario
  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain filterChain) throws ServletException, IOException {
    String header = request.getHeader("Authorization");

    if (header != null && header.startsWith("Bearer ")) {
      String token = header.substring(7); // se quita "Bearer "
      String correo = jwtService.obtenerCorreo(token);

      if (correo != null) {
        try {
          // Se busca el usuario en la BD (asi, si el admin le cambio el rol, se usa el rol nuevo)
          UserDetails usuario = userDetailsService.loadUserByUsername(correo);
          UsernamePasswordAuthenticationToken autenticacion =
              new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
          SecurityContextHolder.getContext().setAuthentication(autenticacion);
        } catch (UsernameNotFoundException e) {
          // El usuario fue eliminado: el token ya no sirve
        }
      }
    }

    // Continua con la peticion
    filterChain.doFilter(request, response);
  }
}
