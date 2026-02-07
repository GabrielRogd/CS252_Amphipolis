package model;

import java.io.Serializable;

import java.util.Optional;

/**
 * A single tile from the Amphipolis game.
 */
public interface Tile extends Serializable {

    /**
     * Get the category of this tile.
     *
     * @return tile category (mosaika, agalmata, etc)
     */
    TileCategory getCategory();

    /**
     * Get the color of this tile if it has one.
     *
     * @return optional color (empty for landslides)
     */
    Optional<TileColor> getColor();

    /**
     * Check if this tile is claimed.
     *
     * @return true if a player has claimed this tile
     */
    boolean isClaimed();

    /**
     * Get the player who claimed this tile.
     *
     * @return optional player ID, empty if unclaimed
     */
    Optional<String> getClaimedByPlayerId();

    /**
     * Claim this tile for a player.
     *
     * @param playerId the player claiming the tile
     */
    void claim(String playerId);

    /**
     * Get the point value of this tile.
     *
     * @return point value (may be 0)
     */
    int getPointValue();
}
