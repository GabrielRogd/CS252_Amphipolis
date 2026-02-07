package model;

import java.io.Serializable;

import java.util.List;

/**
 * A player in the Amphipolis game with tiles, characters, and a color.
 */
public interface Player extends Serializable {

    /**
     * Get the unique player identifier.
     *
     * @return player ID (e.g., "P1", "THIEF")
     */
    String getId();

    /**
     * Get the display name for UI.
     *
     * @return display name
     */
    String getDisplayName();

    /**
     * Get the player's color.
     *
     * @return player color
     */
    PlayerColor getColor();

    /**
     * Add a tile to the player's collection.
     *
     * @param tile the tile to add
     */
    void addTile(Tile tile);

    /**
     * Returns the tiles collected by this player.
     *
     * @return list of collected tiles
     */
    List<Tile> getCollectedTiles();

    /**
     * Returns the characters that belong to the player.
     *
     * @return list of characters
     */
    List<Character> getCharacters();

    /**
     * Adds a character card to this player.
     *
     * @param character the character to add
     */
    void addCharacter(Character character);

    /**
     * Clears this player's tiles and resets their character cards for a new game.
     */
    void reset();
}
