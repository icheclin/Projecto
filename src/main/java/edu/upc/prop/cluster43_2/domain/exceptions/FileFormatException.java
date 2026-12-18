package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * Una línea de un fichero importado es errónea.
 * <p>
 * El mensaje empieza por el número de línea, por ejemplo {@code "Line 3: Missing role"}.
 *
 * @author Marc Guardi Porras
 */
public class FileFormatException extends DomainException {
    // Línea del fichero con el error, empezando por 1
    private final int line;

    /**
     * Crea la excepción para una línea del fichero.
     *
     * @param line número de línea, empezando por 1
     * @param message descripción del error
     * @param cause error concreto de la línea
     */
    public FileFormatException(int line, String message, Throwable cause) {
        super("Line " + line + ": " + message, cause);
        this.line = line;
    }

    /**
     * Devuelve la línea del error.
     *
     * @return el número de línea, empezando por 1
     */
    public int getLine() {
        return line;
    }
}
