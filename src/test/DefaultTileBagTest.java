package test;

import model.DefaultTileBag;
import model.LandslideTile;
import model.Tile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultTileBagTest {

    @Test
    void initializeCreatesStandard135Tiles() {
        DefaultTileBag bag = new DefaultTileBag();
        bag.initialize();
        assertEquals(135, bag.remainingTileCount());
        assertFalse(bag.isEmpty());
    }

    @Test
    void drawTilesReducesCountAndReturnsUnmodifiableList() {
        DefaultTileBag bag = new DefaultTileBag();
        bag.initialize();

        List<Tile> drawn = bag.drawTiles(4);
        assertEquals(4, drawn.size());
        assertEquals(131, bag.remainingTileCount());

        assertThrows(UnsupportedOperationException.class, () -> drawn.add(new LandslideTile()));
    }
}
