package it.unibo.unimanager.model;

/** A course of the university, with its weight in credits (CFU). Immutable. */
public final class Course {

    /** Minimum number of credits of a course. */
    public static final int MIN_CREDITS = 1;
    /** Maximum number of credits of a course. */
    public static final int MAX_CREDITS = 30;

    private final int id;
    private final String name;
    private final int credits;

    /**
     * @param id internal identifier
     * @param name name of the course (required)
     * @param credits credits (CFU), between {@value #MIN_CREDITS} and {@value #MAX_CREDITS}
     * @throws DomainException if the name is blank or the credits are out of range
     */
    public Course(final int id, final String name, final int credits) {
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new DomainException("Credits (CFU) must be between " + MIN_CREDITS + " and " + MAX_CREDITS + ".");
        }
        this.id = id;
        this.name = Validation.requireNonBlank(name, "Course name");
        this.credits = credits;
    }

    /** @return the internal identifier */
    public int getId() {
        return id;
    }

    /** @return the name of the course */
    public String getName() {
        return name;
    }

    /** @return the credits */
    public int getCredits() {
        return credits;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Course && ((Course) other).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + credits + " CFU)";
    }
}
