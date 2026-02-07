package model;

/**
 * A statue tile (Caryatid or Sphinx).
 */
public class StatueTile extends AbstractTile {

    private final StatueType statueType;

    /**
     * Create a statue tile.
     * @param statueType Caryatid or Sphinx
     */
    public StatueTile(StatueType statueType) {
        super(TileCategory.AGALMATA, null, 0);
        this.statueType = statueType;
    }

    public StatueType getStatueType() {
        return statueType;
    }
}
