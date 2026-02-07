package model;

import java.io.Serializable;

import java.util.List;

/**
 * Holds the mutable game state: players, board, tiles, turn order, and scoring.
 */
public interface GameState extends Serializable {

    /**
     * Get all players in this game.
     *
     * @return list of players
     */
    List<Player> getPlayers();

    /**
     * Get the game board.
     *
     * @return board
     */
    Board getBoard();

    /**
     * Get the tile bag.
     *
     * @return tile bag
     */
    TileBag getTileBag();

    /**
     * Get the turn manager.
     *
     * @return turn manager
     */
    TurnManager getTurnManager();

    /**
     * Get the score calculator.
     *
     * @return score calculator
     */
    ScoreCalculator getScoreCalculator();

    /**
     * Check if game is initialized.
     *
     * @return true once initialization finished
     */
    boolean isInitialized();

    /**
     * Update the initialization indicator.
     *
     * @param initialized new state
     */
    void setInitialized(boolean initialized);

    /**
     * Check if the game is over.
     *
     * @return true if game reached terminal state
     */
    boolean isGameOver();

    /**
     * Update the game over flag.
     *
     * @param gameOver true when no more turns allowed
     */
    void setGameOver(boolean gameOver);

    /**
     * @return the player who won, or null if undecided
     */
    Player getWinner();

    /**
     * Registers the winner.
     *
     * @param winner winning player
     */
    void setWinner(Player winner);
}
