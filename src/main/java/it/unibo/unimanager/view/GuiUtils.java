package it.unibo.unimanager.view;

import java.awt.Component;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;

/** Support functions shared by the view panels. */
final class GuiUtils {

    private GuiUtils() {
        // utility class: cannot be instantiated
    }

    /**
     * Shows an error message.
     *
     * @param parent component the dialog is centered on
     * @param message text to show
     */
    static void showError(final Component parent, final String message) {
        JOptionPane.showMessageDialog(parent, message, "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Replaces the content of a combo box keeping, when possible, the selection.
     *
     * @param <T> type of the elements
     * @param comboBox the combo box to update
     * @param elements the new elements
     */
    static <T> void fill(final JComboBox<T> comboBox, final List<T> elements) {
        final Object selected = comboBox.getSelectedItem();
        comboBox.removeAllItems();
        for (final T element : elements) {
            comboBox.addItem(element);
        }
        if (selected != null && elements.contains(selected)) {
            comboBox.setSelectedItem(selected);
        }
    }
}
