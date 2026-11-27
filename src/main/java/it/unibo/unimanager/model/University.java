package it.unibo.unimanager.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * Entry point of the model: it holds students, courses, exam sessions and grades
 * and enforces the domain rules. The returned entities are either immutable or
 * exposed read-only.
 */
public final class University {

    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private final Map<Integer, ExamSession> examSessions = new LinkedHashMap<>();
    private final List<Grade> grades = new ArrayList<>();
    private final Set<String> studentNumbers = new HashSet<>();
    private final List<UniversityListener> listeners = new ArrayList<>();

    private int nextStudentId = 1;
    private int nextCourseId = 1;
    private int nextExamSessionId = 1;
    private int nextGradeId = 1;

    /**
     * Registers a listener, notified after every successful change.
     *
     * @param listener the listener to add
     */
    public void addListener(final UniversityListener listener) {
        listeners.add(listener);
    }

    /**
     * Adds a student.
     *
     * @param firstName first name of the student
     * @param lastName last name of the student
     * @param studentNumber student number, unique in the university
     * @return the created student
     * @throws DuplicateStudentNumberException if the student number is already in use
     * @throws DomainException if a field is blank
     */
    public Student addStudent(final String firstName, final String lastName, final String studentNumber) {
        final Student student = new Student(nextStudentId, firstName, lastName, studentNumber);
        if (!studentNumbers.add(student.getStudentNumber())) {
            throw new DuplicateStudentNumberException(student.getStudentNumber());
        }
        nextStudentId++;
        students.put(student.getId(), student);
        notifyListeners();
        return student;
    }

    /**
     * Adds a course.
     *
     * @param name name of the course
     * @param credits credits (CFU)
     * @return the created course
     * @throws DomainException if the name is blank or the credits are not valid
     */
    public Course addCourse(final String name, final int credits) {
        final Course course = new Course(nextCourseId, name, credits);
        nextCourseId++;
        courses.put(course.getId(), course);
        notifyListeners();
        return course;
    }

    /**
     * Creates an exam session for an existing course.
     *
     * @param courseId identifier of the course
     * @param date date of the session
     * @param location place of the session
     * @return the created exam session
     * @throws EntityNotFoundException if the course does not exist
     * @throws DomainException if the location is blank
     */
    public ExamSession createExamSession(final int courseId, final LocalDate date, final String location) {
        final Course course = findCourse(courseId);
        final ExamSession examSession = new ExamSession(nextExamSessionId, course, date, location);
        nextExamSessionId++;
        examSessions.put(examSession.getId(), examSession);
        notifyListeners();
        return examSession;
    }

    /**
     * Enrolls a student in an exam session.
     *
     * @param studentId identifier of the student
     * @param examSessionId identifier of the exam session
     * @throws EntityNotFoundException if the student or the session do not exist
     * @throws InvalidEnrollmentException if the student is already enrolled
     */
    public void enrollStudent(final int studentId, final int examSessionId) {
        final Student student = findStudent(studentId);
        findExamSession(examSessionId).enroll(student);
        notifyListeners();
    }

    /**
     * Registers the grade of a student in an exam session. The student must be
     * enrolled and must not already have a grade for the same session.
     *
     * @param studentId identifier of the student
     * @param examSessionId identifier of the exam session
     * @param value grade between 18 and 30
     * @param honors {@code true} for "30 with honors"
     * @return the registered grade
     * @throws EntityNotFoundException if the student or the session do not exist
     * @throws InvalidEnrollmentException if the student is not enrolled in the session
     * @throws DuplicateGradeException if the student already has a grade for the session
     * @throws InvalidGradeException if the grade breaks its constraints
     */
    public Grade registerGrade(final int studentId, final int examSessionId, final int value,
            final boolean honors) {
        final Student student = findStudent(studentId);
        final ExamSession examSession = findExamSession(examSessionId);
        if (!examSession.isEnrolled(student)) {
            throw new InvalidEnrollmentException(
                    student.getFullName() + " is not enrolled in exam session " + examSessionId + ".");
        }
        final boolean alreadyRegistered = grades.stream()
                .anyMatch(g -> g.getStudent().equals(student) && g.getExamSession().equals(examSession));
        if (alreadyRegistered) {
            throw new DuplicateGradeException(student, examSession);
        }
        final Grade grade = new Grade(nextGradeId, student, examSession, value, honors, LocalDate.now());
        nextGradeId++;
        grades.add(grade);
        notifyListeners();
        return grade;
    }

    /**
     * Computes the average of a student's grades with the given strategy.
     *
     * @param studentId identifier of the student
     * @param calculator the calculation strategy
     * @return the average, or an empty value if the student has no grades
     * @throws EntityNotFoundException if the student does not exist
     */
    public OptionalDouble studentAverage(final int studentId, final AverageCalculator calculator) {
        findStudent(studentId);
        return calculator.calculate(gradesOfStudent(studentId));
    }

    /**
     * Computes the arithmetic average of the grades of a course, over all students.
     *
     * @param courseId identifier of the course
     * @return the average, or an empty value if the course has no grades
     * @throws EntityNotFoundException if the course does not exist
     */
    public OptionalDouble courseAverage(final int courseId) {
        findCourse(courseId);
        return new ArithmeticAverage().calculate(gradesOfCourse(courseId));
    }

    /**
     * @param studentId identifier of the student
     * @return the grades of the student, in registration order
     */
    public List<Grade> gradesOfStudent(final int studentId) {
        return grades.stream().filter(g -> g.getStudent().getId() == studentId).toList();
    }

    /**
     * @param courseId identifier of the course
     * @return the grades obtained in the sessions of the course, in registration order
     */
    public List<Grade> gradesOfCourse(final int courseId) {
        return grades.stream().filter(g -> g.getCourse().getId() == courseId).toList();
    }

    /**
     * @param id identifier of the student
     * @return the student
     * @throws EntityNotFoundException if it does not exist
     */
    public Student findStudent(final int id) {
        final Student student = students.get(id);
        if (student == null) {
            throw new EntityNotFoundException("Student", id);
        }
        return student;
    }

    /**
     * @param id identifier of the course
     * @return the course
     * @throws EntityNotFoundException if it does not exist
     */
    public Course findCourse(final int id) {
        final Course course = courses.get(id);
        if (course == null) {
            throw new EntityNotFoundException("Course", id);
        }
        return course;
    }

    /**
     * @param id identifier of the exam session
     * @return the exam session
     * @throws EntityNotFoundException if it does not exist
     */
    public ExamSession findExamSession(final int id) {
        final ExamSession examSession = examSessions.get(id);
        if (examSession == null) {
            throw new EntityNotFoundException("Exam session", id);
        }
        return examSession;
    }

    /** @return an unmodifiable copy of the students, in insertion order */
    public List<Student> getStudents() {
        return List.copyOf(students.values());
    }

    /** @return an unmodifiable copy of the courses, in insertion order */
    public List<Course> getCourses() {
        return List.copyOf(courses.values());
    }

    /** @return an unmodifiable copy of the exam sessions, in insertion order */
    public List<ExamSession> getExamSessions() {
        return List.copyOf(examSessions.values());
    }

    /** @return an unmodifiable copy of the grades, in registration order */
    public List<Grade> getGrades() {
        return List.copyOf(grades);
    }

    private void notifyListeners() {
        for (final UniversityListener listener : listeners) {
            listener.universityChanged();
        }
    }
}
