package it.unibo.unimanager.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Titled panel that lays out label/field pairs on consecutive rows. */
final class Form extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Insets MARGINS = new Insets(4, 6, 4, 6);

    private int row;

    /**
     * @param title title shown in the border of the panel
     */
    Form(final String title) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder(title));
    }

    /**
     * Adds a row with a label and a field.
     *
     * @param label text of the label
     * @param field input component
     */
    void add(final String label, final JComponent field) {
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row++;
        constraints.insets = MARGINS;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        add(field, constraints);
    }

    /**
     * Adds a row with only a button, aligned to the right.
     *
     * @param button the button to add
     */
    void add(final JButton button) {
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row++;
        constraints.gridx = 1;
        constraints.insets = MARGINS;
        constraints.anchor = GridBagConstraints.EAST;
        add(button, constraints);
    }
}
