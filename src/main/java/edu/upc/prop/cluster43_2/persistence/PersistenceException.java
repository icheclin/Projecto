package edu.upc.prop.cluster43_2.persistence;

/**
 * Error al guardar o cargar el estado del sistema.
 * El mensaje indica el fichero.
 *
 * @author Patricio André Rojas Condori
 */
public class PersistenceException extends RuntimeException {
    /**
     * Crea la exception con un mensaje.
     *
     * @param message descripcion del error
     */
    public PersistenceException(String message) {
        super(message);
    }

    /**
     * Crea la exception con un mensaje y la exception que la ha provocado.
     *
     * @param message descripcion del error
     * @param cause exception original
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
