package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rectangular area on the board that can host tiles of a specific category.
 */
public class BoardRegion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final RegionType regionType;
    private final int capacity;
    private final List<Tile> tiles = new ArrayList<>();

    /**
     * Create a board region.
     * @param regionType which region this is
     * @param capacity max tiles it can hold
     */
    public BoardRegion(RegionType regionType, int capacity) {
        this.regionType = regionType;
        this.capacity = capacity;
    }

    public RegionType getRegionType() {
        return regionType;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Tile> getTiles() {
        return Collections.unmodifiableList(new ArrayList<>(tiles));
    }

    public void addTile(Tile tile) {
        if (tiles.size() >= capacity) {
            throw new IllegalStateException("Region is full");
        }
        tiles.add(tile);
    }

    public List<Tile> removeTiles(int maxTiles) {
        List<Tile> removed = new ArrayList<>();
        while (!tiles.isEmpty() && removed.size() < maxTiles) {
            removed.add(tiles.remove(tiles.size() - 1));
        }
        return Collections.unmodifiableList(removed);
    }

    public int size() {
        return tiles.size();
    }

    public void clear() {
        tiles.clear();
    }
}
