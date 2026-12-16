package cl.duoc.tutorvirtual.backend.controllers;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Estado del servicio para monitores externos (UptimeRobot, Render, etc.).
 * Es publica (ver SecurityConfig): no necesita token, asi el monitor no recibe 401.
 * Acepta GET y HEAD, porque algunos monitores solo envian HEAD.
 *  - 200 "UP"   → el backend y la base de datos responden.
 *  - 503 "DOWN" → el backend corre, pero la base de datos no responde (el monitor lo marca caido).
 */
@RestController
public class StatusController {

  private final DataSource dataSource;

  public StatusController(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  // Responde 200 sin pedir token (para UptimeRobot)
  @RequestMapping(value = {"/api/v1/status", "/"}, method = {RequestMethod.GET, RequestMethod.HEAD})
  public ResponseEntity<Map<String, Object>> status() {
    boolean baseDatosOk = baseDeDatosResponde();

    Map<String, Object> cuerpo = new LinkedHashMap<>();
    cuerpo.put("estado", baseDatosOk ? "UP" : "DOWN");
    cuerpo.put("servicio", "tutorvirtual-backend");
    cuerpo.put("baseDatos", baseDatosOk ? "UP" : "DOWN");
    cuerpo.put("segundosActivo", ManagementFactory.getRuntimeMXBean().getUptime() / 1000);
    cuerpo.put("fecha", Instant.now().toString());

    return ResponseEntity.status(baseDatosOk ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
        .cacheControl(CacheControl.noStore()) // que ningun proxy guarde una respuesta vieja
        .body(cuerpo);
  }

  /** Pide una conexion a la base y comprueba que responda en menos de 2 segundos. */
  private boolean baseDeDatosResponde() {
    try (Connection conexion = dataSource.getConnection()) {
      return conexion.isValid(2);
    } catch (Exception e) {
      return false;
    }
  }
}
