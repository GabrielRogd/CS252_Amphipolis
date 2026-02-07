package model;

import java.io.Serializable;

import java.util.List;

/**
 * Manages turn order and determines whose turn it is.
 */
public interface TurnManager extends Serializable {

    /**
     * Set up the turn order.
     * @param players list of players in the game
     */
    void initialize(List<Player> players);

    /**
     * @return the player whose turn it currently is
     */
    Player getCurrentPlayer();

    /**
     * Move to the next player.
     * @return the new current player
     */
    Player advanceTurn();

    /**
     * See who goes next without actually advancing.
     * @return the next player
     */
    Player peekNextPlayer();

    /**
     * Set which player goes first.
     * @param playerId the starting player's ID
     */
    void setStartingPlayer(String playerId);

    /**
     * Check if turn manager is initialized.
     *
     * @return true if initialized
     */
    boolean isInitialized();
}
