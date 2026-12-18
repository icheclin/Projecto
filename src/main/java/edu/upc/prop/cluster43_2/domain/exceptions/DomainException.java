package edu.upc.prop.cluster43_2.domain.exceptions;

/**
 * Error del dominio: la operación no cumple alguna regla del sistema.
 * <p>
 * Es la clase base de todas las excepciones propias. Hereda de {@link RuntimeException}.
 *
 * @author Marc Guardi Porras
 */
public class DomainException extends RuntimeException {
    /**
     * Crea la excepción sin mensaje.
     */
    public DomainException() {
        super();
    }

    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public DomainException(String message) {
        super(message);
    }

    /**
     * Crea la excepción con un mensaje y la excepción que la ha provocado.
     *
     * @param message descripción del error
     * @param cause excepción original
     */
    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
