package cl.duoc.tutorvirtual.backend.services;

/**
 * Valida un RUT chileno con el algoritmo "módulo 11" (la misma regla que usa la app).
 * Ej: 12345678-5 es válido, 12345678-9 no.
 */
public class RutValidador {

  /** Deja el RUT sin puntos y con la K en mayúscula: "12.345.678-k" -> "12345678-K" */
  public static String limpiar(String rut) {
    return rut.trim().replace(".", "").toUpperCase();
  }

  public static boolean esValido(String rut) {
    String limpio = limpiar(rut);
    if (!limpio.matches("[0-9]+-[0-9K]")) {
      return false;
    }
    String numero = limpio.substring(0, limpio.indexOf('-'));
    char digitoIngresado = limpio.charAt(limpio.length() - 1);

    // Se multiplican los dígitos de derecha a izquierda por 2, 3, 4, 5, 6, 7, 2, 3...
    int suma = 0;
    int multiplicador = 2;
    for (int i = numero.length() - 1; i >= 0; i--) {
      suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
      multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
    }

    int resultado = 11 - (suma % 11);
    char digitoCorrecto;
    if (resultado == 11) {
      digitoCorrecto = '0';
    } else if (resultado == 10) {
      digitoCorrecto = 'K';
    } else {
      digitoCorrecto = (char) ('0' + resultado);
    }
    return digitoIngresado == digitoCorrecto;
  }
}
