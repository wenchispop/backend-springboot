package cl.duoc.tutorvirtual.backend.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Crea y lee los tokens JWT.
 * Un JWT es un texto firmado que dice "este usuario ya inicio sesion".
 * La app lo guarda y lo manda en cada peticion: "Authorization: Bearer <token>".
 */
@Service
public class JwtService {

  // Clave secreta para firmar (application.properties)
  @Value("${jwt.clave-secreta}")
  private String claveSecreta;

  // Cuanto dura el token en milisegundos (24 horas)
  @Value("${jwt.duracion-ms}")
  private long duracionMs;

  /** Crea un token que guarda el correo del usuario y su rol. */
  public String generarToken(String correo, String rol) {
    Date ahora = new Date();
    return Jwts.builder()
        .subject(correo)
        .claim("rol", rol)
        .issuedAt(ahora)
        .expiration(new Date(ahora.getTime() + duracionMs))
        .signWith(obtenerClave())
        .compact();
  }

  /**
   * Revisa la firma y la fecha del token.
   * Si es valido devuelve el correo; si es falso o vencio devuelve null.
   */
  public String obtenerCorreo(String token) {
    try {
      return Jwts.parser()
          .verifyWith(obtenerClave())
          .build()
          .parseSignedClaims(token)
          .getPayload()
          .getSubject();
    } catch (Exception e) {
      return null;
    }
  }

  // Convierte la clave secreta (Base64) en la llave para firmar
  private SecretKey obtenerClave() {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(claveSecreta));
  }
}
