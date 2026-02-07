package view;

import java.util.List;
import model.GameState;
import model.RegionType;
import model.ScoreBreakdown;
import model.CharacterAbilityContext.RegionSummary;

/**
 * Callback interface for the view to receive updates and user input from the controller.
 */
public interface GameView {

    /**
     * Update the board display with current game state.
     * @param state current game state
     */
    void renderBoard(GameState state);

    /**
     * Ask the player to choose a region.
     * @param summaries available regions with tile counts
     * @return the region the player selected
     */
    RegionType promptRegionSelection(List<RegionSummary> summaries);

    /**
     * Display a message to the user.
     * @param message text to show
     */
    void showMessage(String message);

    /**
     * Update the turn timer display.
     * @param secondsRemaining seconds left in this turn
     */
    void updateTimer(int secondsRemaining);

    /**
     * Display the final scores and winner.
     * @param scores player scores sorted by total
     */
    void showWinner(List<ScoreBreakdown> scores);

    /**
     * Show an error message.
     * @param message error description
     * @param error exception that caused the error (can be null)
     */
    void showError(String message, Throwable error);
}
