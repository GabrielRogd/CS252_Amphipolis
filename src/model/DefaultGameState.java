package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the game board, players, tile bag, turn order, and scoring system.
 */
public class DefaultGameState implements GameState {

    private static final long serialVersionUID = 1L;

    private final List<Player> players;
    private final Board board;
    private final TileBag tileBag;
    private final TurnManager turnManager;
    private final ScoreCalculator scoreCalculator;
    private boolean initialized;
    private boolean gameOver;
    private Player winner;

    public DefaultGameState(List<Player> players,
                            Board board,
                            TileBag tileBag,
                            TurnManager turnManager,
                            ScoreCalculator scoreCalculator) {
        this.players = Collections.unmodifiableList(new ArrayList<>(players));
        this.board = board;
        this.tileBag = tileBag;
        this.turnManager = turnManager;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public List<Player> getPlayers() {
        return players;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    @Override
    public TileBag getTileBag() {
        return tileBag;
    }

    @Override
    public TurnManager getTurnManager() {
        return turnManager;
    }

    @Override
    public ScoreCalculator getScoreCalculator() {
        return scoreCalculator;
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    @Override
    public Player getWinner() {
        return winner;
    }

    @Override
    public void setWinner(Player winner) {
        this.winner = winner;
    }
}
