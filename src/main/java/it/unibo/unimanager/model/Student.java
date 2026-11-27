package it.unibo.unimanager.model;

/**
 * A student of the university. The object is immutable: identifier, student
 * number and personal data never change after creation.
 */
public final class Student {

    private final int id;
    private final String firstName;
    private final String lastName;
    private final String studentNumber;

    /**
     * @param id internal identifier
     * @param firstName first name (required)
     * @param lastName last name (required)
     * @param studentNumber student number, the "matricola" (required)
     * @throws DomainException if a text field is blank
     */
    public Student(final int id, final String firstName, final String lastName, final String studentNumber) {
        this.id = id;
        this.firstName = Validation.requireNonBlank(firstName, "First name");
        this.lastName = Validation.requireNonBlank(lastName, "Last name");
        this.studentNumber = Validation.requireNonBlank(studentNumber, "Student number");
    }

    /** @return the internal identifier */
    public int getId() {
        return id;
    }

    /** @return the first name */
    public String getFirstName() {
        return firstName;
    }

    /** @return the last name */
    public String getLastName() {
        return lastName;
    }

    /** @return the student number */
    public String getStudentNumber() {
        return studentNumber;
    }

    /** @return first name and last name separated by a space */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Student && ((Student) other).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " - " + lastName + " " + firstName + " (" + studentNumber + ")";
    }
}
