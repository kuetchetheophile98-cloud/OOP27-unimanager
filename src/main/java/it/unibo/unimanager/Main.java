package it.unibo.unimanager;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import it.unibo.unimanager.controller.UniManagerController;
import it.unibo.unimanager.model.University;
import it.unibo.unimanager.view.MainFrame;

/** Entry point of the application: it wires model, controller and view together. */
public final class Main {

    private Main() {
        // launcher class: cannot be instantiated
    }

    /**
     * @param args command-line arguments (unused)
     */
    
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException e) {
                // continue with the default Swing look and feel
            }
            final UniManagerController controller = new UniManagerController(new University());
            new MainFrame(controller).setVisible(true);
        });
    }
}
