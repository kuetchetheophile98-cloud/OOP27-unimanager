package it.unibo.unimanager.model;

/** Raised when a grade breaks its constraints (18-30, honors only with 30). */
public class InvalidGradeException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message description of the violated constraint
     */
    public InvalidGradeException(final String message) {
        super(message);
    }
}
