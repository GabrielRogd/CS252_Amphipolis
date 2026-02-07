package model;

import java.io.Serializable;

/**
 * Simple score breakdown for a player.
 */
public class ScoreBreakdown implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String playerId;
    private final int mosaicPoints;
    private final int skeletonPoints;
    private final int amphoraPoints;
    private final int statuePoints;

    public ScoreBreakdown(String playerId, int mosaicPoints, int skeletonPoints, int amphoraPoints, int statuePoints) {
        this.playerId = playerId;
        this.mosaicPoints = mosaicPoints;
        this.skeletonPoints = skeletonPoints;
        this.amphoraPoints = amphoraPoints;
        this.statuePoints = statuePoints;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getMosaicPoints() {
        return mosaicPoints;
    }

    public int getSkeletonPoints() {
        return skeletonPoints;
    }

    public int getAmphoraPoints() {
        return amphoraPoints;
    }

    public int getStatuePoints() {
        return statuePoints;
    }

    public int getTotalPoints() {
        return mosaicPoints + skeletonPoints + amphoraPoints + statuePoints;
    }
}
