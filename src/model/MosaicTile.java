package model;

/**
 * A mosaic tile. Only the color matters for scoring.
 */
public class MosaicTile extends AbstractTile {

    /**
     * Create a mosaic tile.
     * @param color the tile color
     */
    public MosaicTile(TileColor color) {
        super(TileCategory.MOSAIKA, color, 0);
    }
}
