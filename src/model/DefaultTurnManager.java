package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Circular turn order implementation.
 */
public class DefaultTurnManager implements TurnManager {

    private static final long serialVersionUID = 1L;

    private final List<Player> players = new ArrayList<>();
    private int cursor = 0;
    private boolean initialized;

    @Override
    public void initialize(List<Player> orderedPlayers) {
        if (orderedPlayers == null || orderedPlayers.isEmpty()) {
            throw new IllegalArgumentException("Need at least one player");
        }
        players.clear();
        players.addAll(orderedPlayers);
        cursor = 0;
        initialized = true;
    }

    @Override
    public Player getCurrentPlayer() {
        ensureInitialized();
        return players.get(cursor);
    }

    @Override
    public Player advanceTurn() {
        ensureInitialized();
        cursor = (cursor + 1) % players.size();
        return getCurrentPlayer();
    }

    @Override
    public Player peekNextPlayer() {
        ensureInitialized();
        return players.get((cursor + 1) % players.size());
    }

    @Override
    public void setStartingPlayer(String playerId) {
        ensureInitialized();
        int index = -1;
        for (int i = 0; i < players.size(); i++) {
            if (Objects.equals(players.get(i).getId(), playerId)) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            throw new IllegalArgumentException("Unknown player: " + playerId);
        }
        cursor = index;
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    private void ensureInitialized() {
        if (!initialized) {
            throw new IllegalStateException("TurnManager not initialized");
        }
    }

    /**
     * @return a read-only list of players in turn order
     */
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(new ArrayList<>(players));
    }
}
