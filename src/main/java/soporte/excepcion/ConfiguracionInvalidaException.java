package soporte.excepcion;

import java.util.List;

/**
 * Se lanza cuando el constructor detecta una configuración inválida
 * (campos obligatorios faltantes o reglas de negocio no cumplidas).
 * Contiene la lista completa de errores encontrados.
 */
public class ConfiguracionInvalidaException extends RuntimeException {

    private final List<String> errores;

    public ConfiguracionInvalidaException(List<String> errores) {
        super("La orden de trabajo no es válida (" + errores.size() + " error(es)): " + String.join("; ", errores));
        this.errores = List.copyOf(errores);
    }

    public List<String> obtenerErrores() {
        return errores;
    }
}
