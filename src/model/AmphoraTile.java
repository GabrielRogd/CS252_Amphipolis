package model;

/**
 * An amphora tile. Its color is used for set collection.
 */
public class AmphoraTile extends AbstractTile {

    /**
     * Create an amphora tile.
     * @param color the tile color
     */
    public AmphoraTile(TileColor color) {
        super(TileCategory.AMFOREIS, color, 0);
    }
}
