package game;

import javax.swing.SwingUtilities;

import controller.GameController;
import controller.GameImplementation;
import view.Swing;

/**
 * Entry point for Phase A console prototype.
 * Demonstrates the domain model and basic game flow.
 */
public final class Amphipolis {

    private Amphipolis() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Swing view = new Swing();
            GameController controller = new GameImplementation(view);
            view.bindController(controller);
            view.setVisible(true);
        });
    }
}
