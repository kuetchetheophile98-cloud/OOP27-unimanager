package it.unibo.unimanager.view;

import it.unibo.unimanager.controller.UniManagerController;
import it.unibo.unimanager.model.Course;
import it.unibo.unimanager.model.DomainException;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Tab to add courses and browse the list. */
final class CoursesPanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_CREDITS = 6;

    private final transient UniManagerController controller;
    private final JTextField name = new JTextField(20);
    private final JSpinner credits = new JSpinner(
            new SpinnerNumberModel(DEFAULT_CREDITS, Course.MIN_CREDITS, Course.MAX_CREDITS, 1));
    private final DataTable table = new DataTable("ID", "Course", "CFU");

    CoursesPanel(final UniManagerController controller) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final Form form = new Form("New course");
        form.add("Name", name);
        form.add("CFU", credits);
        final JButton add = new JButton("Add course");
        add.addActionListener(e -> addCourse());
        form.add(add);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void addCourse() {
        try {
            controller.addCourse(name.getText(), (Integer) credits.getValue());
            name.setText("");
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        final List<Object[]> rows = new ArrayList<>();
        for (final Course c : controller.courses()) {
            rows.add(new Object[] {c.getId(), c.getName(), c.getCredits()});
        }
        table.setRows(rows);
    }
}
