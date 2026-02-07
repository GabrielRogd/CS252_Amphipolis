package model;

/**
 * One half of a skeleton (upper/lower) with its size.
 */
public class SkeletonTile extends AbstractTile {

    private final SkeletonSize size;
    private final boolean upperPart;

    /**
     * Create a skeleton tile piece.
     * @param size small, medium, or large
     * @param upperPart true if upper half, false if lower
     */
    public SkeletonTile(SkeletonSize size, boolean upperPart) {
        super(TileCategory.SKELETOS, null, 0);
        this.size = size;
        this.upperPart = upperPart;
    }

    public SkeletonSize getSize() {
        return size;
    }

    public boolean isUpperPart() {
        return upperPart;
    }
}
