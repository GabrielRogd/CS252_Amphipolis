package controller;


import java.util.List;
import java.util.Optional;
import java.nio.file.Path;
import java.io.IOException;
import model.RegionType;
import model.ScoreBreakdown;
import model.Tile;

/**
 * Main game controller managing turn flow, tile drawing, picking, and character abilities.
 */
public interface GameController {

    /**
     * Set up a new game.
     * @param playerNames list of player names (1 for solo mode, 4 for multiplayer)
     */
    void initializeGame(List<String> playerNames);

    /**
     * Draw tiles from the bag and place them on board regions.
     * @return tiles that were drawn
     */
    List<Tile> drawTilesFromBag();

    /**
     * Player picks tiles from a region.
     * @param region which region to take from
     * @param maxTiles max number of tiles to pick (usually 2)
     * @return tiles picked
     */
    List<Tile> pickTiles(RegionType region, int maxTiles);

    /**
     * Activate a character's special ability.
     * @param characterId which character to use
     * @param optionalTarget target region if the ability needs one
     */
    void useCharacterPower(String characterId, Optional<RegionType> optionalTarget);

    /**
     * Calculate final scores for all players.
     * @return list of scores sorted highest to lowest
     */
    List<ScoreBreakdown> calculateScores();

    /**
     * Move to the next player's turn.
     * @return the new current player
     */
    model.Player advanceTurn();

    /**
     * @return the player whose turn it is
     */
    model.Player getCurrentPlayer();

    /**
     * @return true if game has ended
     */
    boolean isGameOver();

    /**
     * @return the winning player if game is over
     */
    Optional<model.Player> checkWinner();

    /**
     * Save the current game to a file.
     * @param targetPath where to save
     */
    void saveGame(Path targetPath) throws IOException;

    /**
     * Load a saved game from file.
     * @param sourcePath file to load from
     */
    void loadGame(Path sourcePath) throws IOException, ClassNotFoundException;

    /**
     * Get the current game status.
     * 
     * @return status object with game state info
     */
    GameStatus getStatus();
}
