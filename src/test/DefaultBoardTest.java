package test;

import model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultBoardTest {

    @Test
    void placeTileRoutesToCorrectRegion() {
        DefaultBoard board = new DefaultBoard();
        board.reset();

        board.placeTile(new MosaicTile(TileColor.KOKKINO));
        board.placeTile(new StatueTile(StatueType.SFIGGA));
        board.placeTile(new SkeletonTile(SkeletonSize.MEGALOS, true));
        board.placeTile(new AmphoraTile(TileColor.MPLE));
        board.placeTile(new LandslideTile());

        assertEquals(1, board.getRegions().get(RegionType.MOSAIKA).size());
        assertEquals(1, board.getRegions().get(RegionType.AGALMATA).size());
        assertEquals(1, board.getRegions().get(RegionType.SKELETOS).size());
        assertEquals(1, board.getRegions().get(RegionType.AMFOREIS).size());
        assertEquals(1, board.getRegions().get(RegionType.EISODOS).size());
    }
}
