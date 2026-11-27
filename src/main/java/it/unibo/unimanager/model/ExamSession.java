package it.unibo.unimanager.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * An exam session ("appello") of a course, on a given date and place, with the
 * list of enrolled students.
 */
public final class ExamSession {

    private final int id;
    private final Course course;
    private final LocalDate date;
    private final String location;
    private final Set<Student> enrolledStudents = new LinkedHashSet<>();

    /**
     * @param id internal identifier
     * @param course course the session belongs to
     * @param date date of the session
     * @param location place of the session (required)
     * @throws DomainException if the location is blank
     */
    public ExamSession(final int id, final Course course, final LocalDate date, final String location) {
        this.id = id;
        this.course = Objects.requireNonNull(course, "The course is required.");
        this.date = Objects.requireNonNull(date, "The date is required.");
        this.location = Validation.requireNonBlank(location, "Location");
    }

    /** @return the internal identifier */
    public int getId() {
        return id;
    }

    /** @return the course of the session */
    public Course getCourse() {
        return course;
    }

    /** @return the date of the session */
    public LocalDate getDate() {
        return date;
    }

    /** @return the place of the session */
    public String getLocation() {
        return location;
    }

    /** @return an unmodifiable view of the enrolled students, in enrollment order */
    public Set<Student> getEnrolledStudents() {
        return Collections.unmodifiableSet(enrolledStudents);
    }

    /**
     * @param student the student to check
     * @return {@code true} if the student is enrolled in this session
     */
    public boolean isEnrolled(final Student student) {
        return enrolledStudents.contains(student);
    }

    /**
     * Enrolls a student in the session.
     *
     * @param student the student to enroll
     * @throws InvalidEnrollmentException if the student is already enrolled
     */
    public void enroll(final Student student) {
        Objects.requireNonNull(student, "The student is required.");
        if (!enrolledStudents.add(student)) {
            throw new InvalidEnrollmentException(
                    student.getFullName() + " is already enrolled in exam session " + id + ".");
        }
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof ExamSession && ((ExamSession) other).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " - " + course.getName() + " on " + date + " (" + location + ")";
    }
}
