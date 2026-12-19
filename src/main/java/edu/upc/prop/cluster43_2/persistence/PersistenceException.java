package edu.upc.prop.cluster43_2.persistence;

import java.nio.file.Path;

/**
 * Error al guardar o cargar el estado del sistema.
 * Si el error es de un fichero concreto, el mensaje empieza por su ruta absoluta seguida del motivo.
 * {@link #getFile()} devuelve esa ruta.
 *
 * @author Patricio André Rojas Condori
 */
public class PersistenceException extends RuntimeException {
    /** Fichero que ha provocado el error, o null si no es de un fichero concreto */
    private final Path file;

    /**
     * Crea la exception con un mensaje
     *
     * @param message descripcion del error
     */
    public PersistenceException(String message) {
        super(message);
        this.file = null;
    }

    /**
     * Crea la exception para un fichero concreto
     *
     * @param file fichero que ha provocado el error
     * @param reason motivo del error
     */
    public PersistenceException(Path file, String reason) {
        super(describe(file, reason));
        this.file = file.toAbsolutePath();
    }

    /**
     * Crea la exception para un fichero concreto, con la exception que la ha provocado.
     *
     * @param file fichero que ha provocado el error
     * @param reason motivo del error
     * @param cause exception original
     */
    public PersistenceException(Path file, String reason, Throwable cause) {
        super(describe(file, reason), cause);
        this.file = file.toAbsolutePath();
    }

    /**
     * Fichero que ha provocado la exception.
     * Sin uso actualmente.
     *
     * @return ruta absoluta del fichero, o null si el error no es de un fichero concreto
     */
    public Path getFile() {
        return file;
    }

    /**
     * Mensaje de error con la ruta del fichero y el motivo.
     */
    private static String describe(Path file, String reason) {
        return file.toAbsolutePath() + ": " + reason;
    }
}
