package it.unibo.unimanager.view;

import it.unibo.unimanager.controller.UniManagerController;
import it.unibo.unimanager.model.DomainException;
import it.unibo.unimanager.model.Student;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Tab to add students and browse the list. */
final class StudentsPanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    private final transient UniManagerController controller;
    private final JTextField firstName = new JTextField(15);
    private final JTextField lastName = new JTextField(15);
    private final JTextField studentNumber = new JTextField(15);
    private final DataTable table = new DataTable("ID", "Last name", "First name", "Student number");

    StudentsPanel(final UniManagerController controller) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final Form form = new Form("New student");
        form.add("First name", firstName);
        form.add("Last name", lastName);
        form.add("Student number", studentNumber);
        final JButton add = new JButton("Add student");
        add.addActionListener(e -> addStudent());
        form.add(add);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void addStudent() {
        try {
            controller.addStudent(firstName.getText(), lastName.getText(), studentNumber.getText());
            firstName.setText("");
            lastName.setText("");
            studentNumber.setText("");
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        final List<Object[]> rows = new ArrayList<>();
        for (final Student s : controller.students()) {
            rows.add(new Object[] {s.getId(), s.getLastName(), s.getFirstName(), s.getStudentNumber()});
        }
        table.setRows(rows);
    }
}
