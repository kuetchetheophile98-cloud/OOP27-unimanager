package it.unibo.unimanager.model;

/** Validation helpers shared by the model entities. */
final class Validation {

    private Validation() {
        // utility class: cannot be instantiated
    }

    /**
     * Checks that a text is present and not made only of spaces.
     *
     * @param value the text to check
     * @param field name of the field, used in the error message
     * @return the text without leading and trailing spaces
     * @throws DomainException if the text is null or blank
     */
    static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new DomainException(field + " is required.");
        }
        return value.trim();
    }
}
