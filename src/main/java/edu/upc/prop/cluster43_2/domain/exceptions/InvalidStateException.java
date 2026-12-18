package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * La operación no se puede hacer en el estado actual: secuaz liquidado, misión completada o no lanzable, intento no
 * pendiente, ciclo en el grafo.
 *
 * @author Marc Guardi Porras
 */
public class InvalidStateException extends DomainException {
    /**
     * Crea la excepción sin mensaje.
     */
    public InvalidStateException() {
        super();
    }

    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public InvalidStateException(String message) {
        super(message);
    }
}
