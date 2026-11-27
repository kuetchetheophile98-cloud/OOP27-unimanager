package it.unibo.unimanager.model;

/**
 * Base exception for every domain-rule violation raised by the model.
 * The view catches this type to show an understandable message to the user.
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message human-readable description of the problem
     */
    public DomainException(final String message) {
        super(message);
    }
}
