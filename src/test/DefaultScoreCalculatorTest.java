package test;

import model.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultScoreCalculatorTest {

    @Test
    void calculateScoresOrdersPlayersAndComputesPoints() {
        BasePlayer p1 = new BasePlayer("P1", "Alice", PlayerColor.MPLE);
        BasePlayer p2 = new BasePlayer("P2", "Bob", PlayerColor.KOKKINO);

        // P1: 4 same-color mosaics => 4 points
        for (int i = 0; i < 4; i++) {
            p1.addTile(new MosaicTile(TileColor.PRASINO));
        }
        // P1: 6-color amphora set => 6 points
        p1.addTile(new AmphoraTile(TileColor.KOKKINO));

        // Both players: equal KARYATIDA count => 3 statue points each
        p1.addTile(new StatueTile(StatueType.KARYATIDA));
        p2.addTile(new StatueTile(StatueType.KARYATIDA));

        DefaultScoreCalculator calculator = new DefaultScoreCalculator();
        List<ScoreBreakdown> results = calculator.calculateScores(Arrays.asList(p1, p2));

        assertEquals(2, results.size());

        ScoreBreakdown first = results.get(0);
        ScoreBreakdown second = results.get(1);

        assertEquals("P1", first.getPlayerId());
        assertEquals(4, first.getMosaicPoints());
        assertEquals(6, first.getAmphoraPoints());
        assertEquals(3, first.getStatuePoints());
        assertEquals(13, first.getTotalPoints());

        assertEquals("P2", second.getPlayerId());
        assertEquals(0, second.getMosaicPoints());
        assertEquals(0, second.getAmphoraPoints());
        assertEquals(3, second.getStatuePoints());
        assertEquals(3, second.getTotalPoints());
    }
}
