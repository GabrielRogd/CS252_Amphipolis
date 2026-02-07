package model;

import java.io.Serializable;

import java.util.List;

/**
 * Computes player scores based on collected tiles.
 */
public interface ScoreCalculator extends Serializable {

    /**
     * Calculate final scores for all players.
     *
     * @param players players to score
     * @return list of score breakdowns sorted by total descending
     */
    List<ScoreBreakdown> calculateScores(List<Player> players);
}
