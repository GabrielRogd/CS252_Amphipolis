package controller;


import java.io.Serializable;

/**
 * Snapshot of controller permissions for the active turn.
 */
public final class GameStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String currentPlayerId;
    private final boolean canDraw;
    private final boolean canPick;
    private final boolean canUseAbility;
    private final boolean canAdvanceTurn;
    private final boolean gameOver;

    public GameStatus(String currentPlayerId,
                      boolean canDraw,
                      boolean canPick,
                      boolean canUseAbility,
                      boolean canAdvanceTurn,
                      boolean gameOver) {
        this.currentPlayerId = currentPlayerId;
        this.canDraw = canDraw;
        this.canPick = canPick;
        this.canUseAbility = canUseAbility;
        this.canAdvanceTurn = canAdvanceTurn;
        this.gameOver = gameOver;
    }

    public String currentPlayerId() {
        return currentPlayerId;
    }

    public boolean canDraw() {
        return canDraw;
    }

    public boolean canPick() {
        return canPick;
    }

    public boolean canUseAbility() {
        return canUseAbility;
    }

    public boolean canAdvanceTurn() {
        return canAdvanceTurn;
    }

    public boolean gameOver() {
        return gameOver;
    }
}
