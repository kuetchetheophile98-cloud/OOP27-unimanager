package it.unibo.unimanager.view;

import it.unibo.unimanager.controller.UniManagerController;
import it.unibo.unimanager.model.Course;
import it.unibo.unimanager.model.DomainException;
import it.unibo.unimanager.model.ExamSession;
import it.unibo.unimanager.model.Student;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Tab to create exam sessions, enroll students and browse the sessions. */
final class ExamSessionsPanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    private final transient UniManagerController controller;
    private final JComboBox<Course> courses = new JComboBox<>();
    private final JTextField date = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField location = new JTextField(15);
    private final JComboBox<ExamSession> examSessions = new JComboBox<>();
    private final JComboBox<Student> students = new JComboBox<>();
    private final DataTable table = new DataTable("ID", "Course", "Date", "Location", "Enrolled");

    ExamSessionsPanel(final UniManagerController controller) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final Form newSession = new Form("New exam session");
        newSession.add("Course", courses);
        newSession.add("Date (YYYY-MM-DD)", date);
        newSession.add("Location", location);
        final JButton create = new JButton("Create exam session");
        create.addActionListener(e -> createExamSession());
        newSession.add(create);

        final Form enrollment = new Form("Enroll in an exam session");
        enrollment.add("Exam session", examSessions);
        enrollment.add("Student", students);
        final JButton enroll = new JButton("Enroll student");
        enroll.addActionListener(e -> enrollStudent());
        enrollment.add(enroll);

        final JPanel forms = new JPanel(new GridLayout(1, 2, 8, 8));
        forms.add(newSession);
        forms.add(enrollment);

        add(forms, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void createExamSession() {
        final Course course = (Course) courses.getSelectedItem();
        if (course == null) {
            GuiUtils.showError(this, "Create at least one course first.");
            return;
        }
        try {
            controller.createExamSession(course.getId(), date.getText(), location.getText());
            location.setText("");
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    private void enrollStudent() {
        final ExamSession examSession = (ExamSession) examSessions.getSelectedItem();
        final Student student = (Student) students.getSelectedItem();
        if (examSession == null || student == null) {
            GuiUtils.showError(this, "At least one exam session and one student are needed.");
            return;
        }
        try {
            controller.enroll(student.getId(), examSession.getId());
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        GuiUtils.fill(courses, controller.courses());
        GuiUtils.fill(examSessions, controller.examSessions());
        GuiUtils.fill(students, controller.students());
        final List<Object[]> rows = new ArrayList<>();
        for (final ExamSession s : controller.examSessions()) {
            rows.add(new Object[] {
                s.getId(), s.getCourse().getName(), s.getDate(), s.getLocation(), s.getEnrolledStudents().size()
            });
        }
        table.setRows(rows);
    }
}
