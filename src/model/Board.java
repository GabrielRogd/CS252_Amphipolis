package model;

import java.io.Serializable;

import java.util.List;
import java.util.Map;

/**
 * The Amphipolis board with five tile regions: entry, mosaics, statues, skeletons, amphorae.
 */
public interface Board extends Serializable {

    /**
     * Reset the board for a new game.
     */
    void reset();

    /**
     * Place a tile on the board based on its category.
     *
     * @param tile the tile to place
     */
    void placeTile(Tile tile);

    /**
     * Remove up to maxTiles from a region.
     *
     * @param region which region to draw from
     * @param maxTiles max tiles to remove (> 0)
     * @return list of removed tiles (may be empty if region is empty)
     */
    List<Tile> drawTiles(RegionType region, int maxTiles);

    /**
     * Check if the entry region has reached capacity.
     *
     * @return true if entry is blocked (16+ tiles)
     */
    boolean isEntryBlocked();

    /**
     * Get all board regions.
     *
     * @return map of regions
     */
    Map<RegionType, BoardRegion> getRegions();
}
