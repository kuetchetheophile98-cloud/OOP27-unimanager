package it.unibo.unimanager.model;

/** Raised when a student is added with a student number that is already in use. */
public class DuplicateStudentNumberException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param studentNumber the student number that is already in use
     */
    public DuplicateStudentNumberException(final String studentNumber) {
        super("A student with student number " + studentNumber + " already exists.");
    }
}
