package it.unibo.unimanager.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibo.unimanager.model.Course;
import it.unibo.unimanager.model.DomainException;
import it.unibo.unimanager.model.Student;
import it.unibo.unimanager.model.University;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UniManagerControllerTest {

    private UniManagerController controller;
    private Course course;

    @BeforeEach
    void setUpController() {
        controller = new UniManagerController(new University());
        course = controller.addCourse("Object-Oriented Programming", 6);
    }

    @Test
    void createsAnExamSessionReadingTheDateAsText() {
        assertEquals(LocalDate.of(2026, 7, 1),
                controller.createExamSession(course.getId(), " 2026-07-01 ", "Room 2.1").getDate());
    }

    @Test
    void unreadableDateIsRejected() {
        assertThrows(DomainException.class, () -> controller.createExamSession(course.getId(), "1 July", "Room"));
        assertThrows(DomainException.class, () -> controller.createExamSession(course.getId(), null, "Room"));
        assertEquals(0, controller.examSessions().size());
    }

    @Test
    void fullFlowProducesTheExpectedAverages() {
        final Student student = controller.addStudent("Mario", "Rossi", "0001");
        final int examSession = controller.createExamSession(course.getId(), "2026-07-01", "Room").getId();
        controller.enroll(student.getId(), examSession);
        controller.registerGrade(student.getId(), examSession, 27, false);

        assertEquals(27.0, controller.arithmeticAverage(student.getId()).getAsDouble(), 1e-9);
        assertEquals(27.0, controller.weightedAverage(student.getId()).getAsDouble(), 1e-9);
        assertEquals(27.0, controller.courseAverage(course.getId()).getAsDouble(), 1e-9);
        assertEquals(1, controller.grades().size());
    }

    @Test
    void listenersRegisteredThroughTheControllerAreNotified() {
        final int[] notifications = {0};
        controller.addListener(() -> notifications[0]++);
        controller.addStudent("Anna", "Bianchi", "0002");
        assertEquals(1, notifications[0]);
    }
}
