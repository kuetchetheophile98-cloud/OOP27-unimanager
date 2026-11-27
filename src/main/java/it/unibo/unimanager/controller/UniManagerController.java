package it.unibo.unimanager.controller;

import it.unibo.unimanager.model.ArithmeticAverage;
import it.unibo.unimanager.model.AverageCalculator;
import it.unibo.unimanager.model.Course;
import it.unibo.unimanager.model.DomainException;
import it.unibo.unimanager.model.ExamSession;
import it.unibo.unimanager.model.Grade;
import it.unibo.unimanager.model.Student;
import it.unibo.unimanager.model.University;
import it.unibo.unimanager.model.UniversityListener;
import it.unibo.unimanager.model.WeightedAverage;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * Application controller: it translates the user actions, expressed as raw data
 * coming from the view, into operations on the {@link University} model.
 * It does not depend on Swing, so it can be tested without a graphical interface.
 */
public final class UniManagerController {

    private final University university;
    private final AverageCalculator arithmetic = new ArithmeticAverage();
    private final AverageCalculator weighted = new WeightedAverage();

    /**
     * @param university the model to control
     */
    public UniManagerController(final University university) {
        this.university = Objects.requireNonNull(university, "The model is required.");
    }

    /**
     * Registers an observer notified at every change of the data.
     *
     * @param listener the observer to register
     */
    public void addListener(final UniversityListener listener) {
        university.addListener(listener);
    }

    /**
     * @param firstName first name of the student
     * @param lastName last name of the student
     * @param studentNumber student number
     * @return the created student
     * @throws DomainException if the data is not valid or the student number is a duplicate
     */
    public Student addStudent(final String firstName, final String lastName, final String studentNumber) {
        return university.addStudent(firstName, lastName, studentNumber);
    }

    /**
     * @param name name of the course
     * @param credits credits (CFU)
     * @return the created course
     * @throws DomainException if the data is not valid
     */
    public Course addCourse(final String name, final int credits) {
        return university.addCourse(name, credits);
    }

    /**
     * @param courseId identifier of the course
     * @param date date in the format YYYY-MM-DD
     * @param location place of the exam session
     * @return the created exam session
     * @throws DomainException if the date cannot be read, the course does not exist or the location is blank
     */
    public ExamSession createExamSession(final int courseId, final String date, final String location) {
        return university.createExamSession(courseId, readDate(date), location);
    }

    /**
     * @param studentId identifier of the student
     * @param examSessionId identifier of the exam session
     * @throws DomainException if the student or the session do not exist or the enrollment is a duplicate
     */
    public void enroll(final int studentId, final int examSessionId) {
        university.enrollStudent(studentId, examSessionId);
    }

    /**
     * @param studentId identifier of the student
     * @param examSessionId identifier of the exam session
     * @param value grade between 18 and 30
     * @param honors {@code true} for "30 with honors"
     * @return the registered grade
     * @throws DomainException if the grade or the enrollment are not valid
     */
    public Grade registerGrade(final int studentId, final int examSessionId, final int value,
            final boolean honors) {
        return university.registerGrade(studentId, examSessionId, value, honors);
    }

    /**
     * @param studentId identifier of the student
     * @return arithmetic average of the student's grades, empty if there are none
     * @throws DomainException if the student does not exist
     */
    public OptionalDouble arithmeticAverage(final int studentId) {
        return university.studentAverage(studentId, arithmetic);
    }

    /**
     * @param studentId identifier of the student
     * @return average of the student's grades weighted by CFU, empty if there are none
     * @throws DomainException if the student does not exist
     */
    public OptionalDouble weightedAverage(final int studentId) {
        return university.studentAverage(studentId, weighted);
    }

    /**
     * @param courseId identifier of the course
     * @return arithmetic average of the grades of the course, empty if there are none
     * @throws DomainException if the course does not exist
     */
    public OptionalDouble courseAverage(final int courseId) {
        return university.courseAverage(courseId);
    }

    /** @return the students, in insertion order */
    public List<Student> students() {
        return university.getStudents();
    }

    /** @return the courses, in insertion order */
    public List<Course> courses() {
        return university.getCourses();
    }

    /** @return the exam sessions, in insertion order */
    public List<ExamSession> examSessions() {
        return university.getExamSessions();
    }

    /** @return the grades, in registration order */
    public List<Grade> grades() {
        return university.getGrades();
    }

    private static LocalDate readDate(final String text) {
        if (text == null) {
            throw new DomainException("The date is required.");
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new DomainException("Invalid date: use the format YYYY-MM-DD.");
        }
    }
}
