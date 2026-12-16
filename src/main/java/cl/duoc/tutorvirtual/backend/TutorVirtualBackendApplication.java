package cl.duoc.tutorvirtual.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend.
 * Al ejecutar este main, Spring Boot levanta un servidor web en el puerto 8080.
 */
@SpringBootApplication
public class TutorVirtualBackendApplication {

  // Arranca el servidor Spring Boot
  public static void main(String[] args) {
    SpringApplication.run(TutorVirtualBackendApplication.class, args);
  }
}
