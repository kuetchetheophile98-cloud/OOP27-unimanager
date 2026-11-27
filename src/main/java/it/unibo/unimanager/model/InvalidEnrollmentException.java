package it.unibo.unimanager.model;

/**
 * Raised when an operation requires or forbids an enrollment in an exam session:
 * a double enrollment, or a grade for a student who is not enrolled.
 */
public class InvalidEnrollmentException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message description of the problem
     */
    public InvalidEnrollmentException(final String message) {
        super(message);
    }
}
