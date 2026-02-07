package model;

import java.util.Optional;

/**
 * Base tile implementation that stores common metadata and claim logic.
 */
public abstract class AbstractTile implements Tile {

    private static final long serialVersionUID = 1L;

    private final TileCategory category;
    private final TileColor color;
    private final int pointValue;
    private String claimedByPlayerId;

    /**
     * Create a tile.
     * @param category tile type
     * @param color tile color (null for skeletons/statues)
     * @param pointValue base points
     */
    protected AbstractTile(TileCategory category, TileColor color, int pointValue) {
        this.category = category;
        this.color = color;
        this.pointValue = pointValue;
    }

    @Override
    public TileCategory getCategory() {
        return category;
    }

    @Override
    public Optional<TileColor> getColor() {
        return Optional.ofNullable(color);
    }

    @Override
    public boolean isClaimed() {
        return claimedByPlayerId != null;
    }

    @Override
    public Optional<String> getClaimedByPlayerId() {
        return Optional.ofNullable(claimedByPlayerId);
    }

    @Override
    public void claim(String playerId) {
        if (isClaimed()) {
            throw new IllegalStateException("Tile already claimed");
        }
        this.claimedByPlayerId = playerId;
    }

    @Override
    public int getPointValue() {
        return pointValue;
    }
}
