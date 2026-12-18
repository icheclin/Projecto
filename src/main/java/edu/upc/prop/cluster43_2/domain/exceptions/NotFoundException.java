package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * Se busca un elemento que no existe: un secuaz, una misión, una ronda o un nodo del grafo.
 *
 * @author Marc Guardi Porras
 */
public class NotFoundException extends DomainException {
    /**
     * Crea la excepción sin mensaje.
     */
    public NotFoundException() {
        super();
    }

    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public NotFoundException(String message) {
        super(message);
    }
}
