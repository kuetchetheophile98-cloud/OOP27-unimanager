package it.unibo.unimanager.model;

/** Raised when an identifier does not match any entity of the university. */
public class EntityNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param type name of the entity that was searched for (shown to the user)
     * @param id the identifier that was not found
     */
    public EntityNotFoundException(final String type, final int id) {
        super(type + " with id " + id + " not found.");
    }
}
