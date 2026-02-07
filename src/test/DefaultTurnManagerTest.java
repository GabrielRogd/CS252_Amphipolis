package test;

import model.BasePlayer;
import model.DefaultTurnManager;
import model.Player;
import model.PlayerColor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class DefaultTurnManagerTest {

    @Test
    void advanceTurnCyclesAndSetStartingPlayerWorks() {
        Player p1 = new BasePlayer("P1", "Alice", PlayerColor.MPLE);
        Player p2 = new BasePlayer("P2", "Bob", PlayerColor.KOKKINO);

        DefaultTurnManager turnManager = new DefaultTurnManager();
        turnManager.initialize(Arrays.asList(p1, p2));

        turnManager.setStartingPlayer("P2");
        assertEquals("P2", turnManager.getCurrentPlayer().getId());
        assertEquals("P1", turnManager.peekNextPlayer().getId());

        turnManager.advanceTurn();
        assertEquals("P1", turnManager.getCurrentPlayer().getId());

        turnManager.advanceTurn();
        assertEquals("P2", turnManager.getCurrentPlayer().getId());
    }
}
