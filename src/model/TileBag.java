package model;

import java.io.Serializable;

import java.util.List;

/**
 * Contains all tiles before they are revealed on the board.
 */
public interface TileBag extends Serializable {

    /**
     * Populate the bag with standard game tile counts.
     */
    void initialize();

    /**
     * Draw tiles from the bag without replacement.
     *
     * @param count max tiles to draw (> 0)
     * @return list of up to count tiles (may be empty if bag empty)
     */
    List<Tile> drawTiles(int count);

    /**
     * Return tiles to the bag (e.g., from ability resolution).
     *
     * @param tiles tiles to reinsert
     */
    void returnTiles(List<Tile> tiles);

    /**
     * Count remaining tiles in bag.
     *
     * @return tiles left to draw (>= 0)
     */
    int remainingTileCount();

    /**
     * Check if bag is empty.
     *
     * @return true iff no tiles remain
     */
    boolean isEmpty();
}
