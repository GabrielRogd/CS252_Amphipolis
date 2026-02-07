package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Default implementation that carries the standard distribution of Amphipolis tiles.
 */
public class DefaultTileBag implements TileBag {

    private static final long serialVersionUID = 1L;

    private final List<Tile> tiles = new ArrayList<>();
    private final Random random = new Random();

    @Override
    public void initialize() {
        tiles.clear();
        addMosaics();
        addStatues();
        addAmphorae();
        addSkeletons();
        addLandslides();
        shuffle();
    }

    @Override
    public List<Tile> drawTiles(int count) {
        List<Tile> drawn = new ArrayList<>();
        while (!tiles.isEmpty() && drawn.size() < count) {
            drawn.add(tiles.remove(tiles.size() - 1));
        }
        return Collections.unmodifiableList(drawn);
    }

    @Override
    public void returnTiles(List<Tile> tilesToReturn) {
        tiles.addAll(tilesToReturn);
        shuffle();
    }

    @Override
    public int remainingTileCount() {
        return tiles.size();
    }

    @Override
    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    private void shuffle() {
        Collections.shuffle(tiles, random);
    }

    private void addMosaics() {
        TileColor[] colors = {TileColor.PRASINO, TileColor.KOKKINO, TileColor.KITRINO};
        for (TileColor color : colors) {
            for (int i = 0; i < 9; i++) {
                tiles.add(new MosaicTile(color));
            }
        }
    }

    private void addStatues() {
        for (int i = 0; i < 12; i++) {
            tiles.add(new StatueTile(StatueType.KARYATIDA));
            tiles.add(new StatueTile(StatueType.SFIGGA));
        }
    }

    private void addAmphorae() {
        TileColor[] colors = {TileColor.MPLE, TileColor.KAFE, TileColor.KOKKINO, TileColor.PRASINO, TileColor.KITRINO, TileColor.MOV};
        for (TileColor color : colors) {
            for (int i = 0; i < 5; i++) {
                tiles.add(new AmphoraTile(color));
            }
        }
    }

    private void addSkeletons() {
        for (int i = 0; i < 10; i++) {
            tiles.add(new SkeletonTile(SkeletonSize.MEGALOS, true));
            tiles.add(new SkeletonTile(SkeletonSize.MEGALOS, false));
        }
        for (int i = 0; i < 5; i++) {
            tiles.add(new SkeletonTile(SkeletonSize.MIKROS, true));
            tiles.add(new SkeletonTile(SkeletonSize.MIKROS, false));
        }
    }

    private void addLandslides() {
        for (int i = 0; i < 24; i++) {
            tiles.add(new LandslideTile());
        }
    }
}
