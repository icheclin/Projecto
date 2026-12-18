package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * Un dato no cumple una regla del sistema: edad, teléfono, probabilidad, botín, reparto o rol no válidos.
 *
 * @author Marc Guardi Porras
 */
public class InvalidDataException extends DomainException {
    /**
     * Crea la excepción sin mensaje.
     */
    public InvalidDataException() {
        super();
    }

    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public InvalidDataException(String message) {
        super(message);
    }
}
