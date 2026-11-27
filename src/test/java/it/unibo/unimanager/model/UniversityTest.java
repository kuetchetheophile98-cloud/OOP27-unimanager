package it.unibo.unimanager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.OptionalDouble;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UniversityTest {

    private static final LocalDate DATE = LocalDate.of(2026, 6, 15);
    private static final double TOLERANCE = 1e-9;

    private University university;
    private Student mario;
    private Student anna;
    private Course oop;
    private Course calculus;
    private ExamSession oopSession;
    private ExamSession calculusSession;

    @BeforeEach
    void setUpUniversity() {
        university = new University();
        mario = university.addStudent("Mario", "Rossi", "0001");
        anna = university.addStudent("Anna", "Bianchi", "0002");
        oop = university.addCourse("Object-Oriented Programming", 6);
        calculus = university.addCourse("Calculus", 12);
        oopSession = university.createExamSession(oop.getId(), DATE, "Room 2.1");
        calculusSession = university.createExamSession(calculus.getId(), DATE, "Room 3.4");
        for (final Student s : new Student[] {mario, anna}) {
            university.enrollStudent(s.getId(), oopSession.getId());
            university.enrollStudent(s.getId(), calculusSession.getId());
        }
    }

    @Test
    void identifiersAreSequential() {
        assertEquals(1, mario.getId());
        assertEquals(2, anna.getId());
        assertEquals(2, university.getStudents().size());
    }

    @Test
    void duplicateStudentNumberIsRejected() {
        assertThrows(DuplicateStudentNumberException.class,
                () -> university.addStudent("Luca", "Verdi", "0001"));
        assertEquals(2, university.getStudents().size());
    }

    @Test
    void rejectedStudentNumberDoesNotConsumeAnIdentifier() {
        assertThrows(DuplicateStudentNumberException.class,
                () -> university.addStudent("Luca", "Verdi", "0001"));
        assertEquals(3, university.addStudent("Luca", "Verdi", "0003").getId());
    }

    @Test
    void blankDataIsRejected() {
        assertThrows(DomainException.class, () -> university.addStudent("  ", "Verdi", "0009"));
        assertThrows(DomainException.class, () -> university.addCourse("", 6));
        assertThrows(DomainException.class, () -> university.addCourse("Physics", 0));
        assertThrows(DomainException.class, () -> university.createExamSession(oop.getId(), DATE, " "));
    }

    @Test
    void creatingAnExamSessionForAMissingCourseFails() {
        assertThrows(EntityNotFoundException.class, () -> university.createExamSession(99, DATE, "Room"));
    }

    @Test
    void doubleEnrollmentIsRejected() {
        assertThrows(InvalidEnrollmentException.class,
                () -> university.enrollStudent(mario.getId(), oopSession.getId()));
        assertEquals(2, oopSession.getEnrolledStudents().size());
    }

    @Test
    void registersAValidGrade() {
        final Grade grade = university.registerGrade(mario.getId(), oopSession.getId(), 28, false);
        assertEquals(28, grade.getValue());
        assertEquals("28", grade.getLabel());
        assertEquals(1, university.getGrades().size());
    }

    @Test
    void gradeMustBeBetween18And30() {
        assertThrows(InvalidGradeException.class,
                () -> university.registerGrade(mario.getId(), oopSession.getId(), 17, false));
        assertThrows(InvalidGradeException.class,
                () -> university.registerGrade(mario.getId(), oopSession.getId(), 31, false));
        assertTrue(university.getGrades().isEmpty());
    }

    @Test
    void honorsCanBeGivenOnlyWithThirty() {
        assertThrows(InvalidGradeException.class,
                () -> university.registerGrade(mario.getId(), oopSession.getId(), 29, true));
        final Grade grade = university.registerGrade(mario.getId(), oopSession.getId(), 30, true);
        assertTrue(grade.hasHonors());
        assertEquals("30L", grade.getLabel());
    }

    @Test
    void gradeRequiresEnrollmentInTheExamSession() {
        final Student luca = university.addStudent("Luca", "Verdi", "0003");
        assertThrows(InvalidEnrollmentException.class,
                () -> university.registerGrade(luca.getId(), oopSession.getId(), 25, false));
    }

    @Test
    void cannotRegisterTwoGradesForTheSameExamSession() {
        university.registerGrade(mario.getId(), oopSession.getId(), 25, false);
        assertThrows(DuplicateGradeException.class,
                () -> university.registerGrade(mario.getId(), oopSession.getId(), 27, false));
        assertEquals(1, university.getGrades().size());
    }

    @Test
    void missingStudentOrExamSessionIsReported() {
        assertThrows(EntityNotFoundException.class,
                () -> university.registerGrade(99, oopSession.getId(), 25, false));
        assertThrows(EntityNotFoundException.class,
                () -> university.registerGrade(mario.getId(), 99, 25, false));
    }

    @Test
    void studentArithmeticAverage() {
        university.registerGrade(mario.getId(), oopSession.getId(), 30, false);
        university.registerGrade(mario.getId(), calculusSession.getId(), 24, false);
        final OptionalDouble average = university.studentAverage(mario.getId(), new ArithmeticAverage());
        assertEquals(27.0, average.getAsDouble(), TOLERANCE);
    }

    @Test
    void studentWeightedAverageUsesTheCredits() {
        university.registerGrade(mario.getId(), oopSession.getId(), 30, false);
        university.registerGrade(mario.getId(), calculusSession.getId(), 24, false);
        // (30 * 6 + 24 * 12) / (6 + 12) = 26
        final OptionalDouble average = university.studentAverage(mario.getId(), new WeightedAverage());
        assertEquals(26.0, average.getAsDouble(), TOLERANCE);
    }

    @Test
    void honorsCountAsThirtyInTheAverage() {
        university.registerGrade(mario.getId(), oopSession.getId(), 30, true);
        university.registerGrade(mario.getId(), calculusSession.getId(), 28, false);
        assertEquals(29.0,
                university.studentAverage(mario.getId(), new ArithmeticAverage()).getAsDouble(), TOLERANCE);
    }

    @Test
    void withoutGradesTheStudentAverageIsEmpty() {
        assertFalse(university.studentAverage(mario.getId(), new ArithmeticAverage()).isPresent());
        assertFalse(university.studentAverage(mario.getId(), new WeightedAverage()).isPresent());
    }

    @Test
    void averageOfAMissingStudentFails() {
        assertThrows(EntityNotFoundException.class,
                () -> university.studentAverage(99, new ArithmeticAverage()));
    }

    @Test
    void courseAverageOverAllStudents() {
        university.registerGrade(mario.getId(), oopSession.getId(), 24, false);
        university.registerGrade(anna.getId(), oopSession.getId(), 30, false);
        university.registerGrade(anna.getId(), calculusSession.getId(), 18, false);
        assertEquals(27.0, university.courseAverage(oop.getId()).getAsDouble(), TOLERANCE);
        assertEquals(18.0, university.courseAverage(calculus.getId()).getAsDouble(), TOLERANCE);
    }

    @Test
    void withoutGradesTheCourseAverageIsEmpty() {
        assertFalse(university.courseAverage(oop.getId()).isPresent());
        assertThrows(EntityNotFoundException.class, () -> university.courseAverage(99));
    }

    @Test
    void returnedListsAreNotModifiable() {
        assertThrows(UnsupportedOperationException.class, () -> university.getStudents().clear());
        assertThrows(UnsupportedOperationException.class, () -> university.getGrades().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> oopSession.getEnrolledStudents().clear());
    }

    @Test
    void listenersAreNotifiedOnlyAfterASuccessfulChange() {
        final int[] notifications = {0};
        university.addListener(() -> notifications[0]++);
        university.addCourse("Physics", 9);
        assertEquals(1, notifications[0]);
        assertThrows(DomainException.class, () -> university.addCourse("", 9));
        assertEquals(1, notifications[0]);
    }
}
