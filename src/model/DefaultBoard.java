package model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Standard board with five regions: entry (capacity 16), mosaics, statues, skeletons, amphorae (each 12).
 */
public class DefaultBoard implements Board {

    private static final long serialVersionUID = 1L;

    private final Map<RegionType, BoardRegion> regions = new EnumMap<>(RegionType.class);

    /**
     * Create a new board with standard region capacities.
     */
    public DefaultBoard() {
        regions.put(RegionType.EISODOS, new BoardRegion(RegionType.EISODOS, 16));
        regions.put(RegionType.MOSAIKA, new BoardRegion(RegionType.MOSAIKA, 12));
        regions.put(RegionType.AGALMATA, new BoardRegion(RegionType.AGALMATA, 12));
        regions.put(RegionType.SKELETOS, new BoardRegion(RegionType.SKELETOS, 12));
        regions.put(RegionType.AMFOREIS, new BoardRegion(RegionType.AMFOREIS, 12));
    }

    /**
     * Clear all regions for a new game.
     */
    @Override
    public void reset() {
        regions.values().forEach(BoardRegion::clear);
    }

    /**
     * Place a tile on the board.
     * @param tile tile to place
     */
    @Override
    public void placeTile(Tile tile) {
        RegionType targetRegion = mapCategoryToRegion(tile.getCategory());
        regions.get(targetRegion).addTile(tile);
    }

    /**
     * Remove tiles from a region.
     * @param region region to draw from
     * @param maxTiles max number to take
     * @return tiles removed
     */
    @Override
    public List<Tile> drawTiles(RegionType region, int maxTiles) {
        return regions.get(region).removeTiles(maxTiles);
    }

    /**
     * Check if entry region is full.
     * @return true if at capacity
     */
    @Override
    public boolean isEntryBlocked() {
        BoardRegion entry = regions.get(RegionType.EISODOS);
        return entry.size() >= entry.getCapacity();
    }

    /**
     * Get all board regions.
     * @return map of all regions
     */
    @Override
    public Map<RegionType, BoardRegion> getRegions() {
        return Collections.unmodifiableMap(regions);
    }

    /**
     * Figure out which region a tile goes in.
     * @param category tile category
     * @return target region
     */
    private RegionType mapCategoryToRegion(TileCategory category) {
        switch (category) {
            case MOSAIKA:
                return RegionType.MOSAIKA;
            case AGALMATA:
                return RegionType.AGALMATA;
            case SKELETOS:
                return RegionType.SKELETOS;
            case AMFOREIS:
                return RegionType.AMFOREIS;
            case KATOLISTHISI:
            default:
                return RegionType.EISODOS;
        }
    }
}
