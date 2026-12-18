package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * Se intenta dar de alta un elemento que ya existe: un secuaz, una misión o un nodo del grafo con un nombre repetido,
 * o una participación repetida.
 *
 * @author Marc Guardi Porras
 */
public class AlreadyExistsException extends DomainException {
    /**
     * Crea la excepción sin mensaje.
     */
    public AlreadyExistsException() {
        super();
    }

    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public AlreadyExistsException(String message) {
        super(message);
    }
}
