package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates final scores from tile collections.
 */
public class DefaultScoreCalculator implements ScoreCalculator {

    private static final long serialVersionUID = 1L;

    /**
     * Calculate final scores for all players.
     * @param players players to calculate scores for
     * @return score breakdowns sorted highest to lowest
     */
    @Override
    public List<ScoreBreakdown> calculateScores(List<Player> players) {
        Map<String, MutableScore> scores = new HashMap<>();
        Map<StatueType, Map<String, Integer>> statueTally = new EnumMap<>(StatueType.class);
        for (StatueType type : StatueType.values()) {
            statueTally.put(type, new HashMap<>());
        }

        for (Player player : players) {
            MutableScore mutableScore = new MutableScore();
            List<Tile> tiles = player.getCollectedTiles();
            mutableScore.mosaicPoints = calculateMosaicPoints(tiles);
            mutableScore.skeletonPoints = calculateSkeletonPoints(tiles);
            mutableScore.amphoraPoints = calculateAmphoraPoints(tiles);
            countStatues(tiles, player.getId(), statueTally);
            scores.put(player.getId(), mutableScore);
        }

        applyStatuePoints(statueTally, scores);

        List<ScoreBreakdown> result = new ArrayList<>();
        for (Player player : players) {
            MutableScore s = scores.get(player.getId());
            result.add(new ScoreBreakdown(
                    player.getId(),
                    s.mosaicPoints,
                    s.skeletonPoints,
                    s.amphoraPoints,
                    s.statuePoints
            ));
        }
        result.sort(Comparator.comparingInt(ScoreBreakdown::getTotalPoints).reversed());
        return Collections.unmodifiableList(result);
    }

    /**
     * Score mosaics: same-color sets of 4 = 4 pts, mixed = 2 pts.
     */
    private int calculateMosaicPoints(List<Tile> tiles) {
        Map<TileColor, Integer> counts = new EnumMap<>(TileColor.class);
        for (Tile tile : tiles) {
            if (tile.getCategory() == TileCategory.MOSAIKA) {
                TileColor color = tile.getColor().orElse(TileColor.PRASINO);
                counts.merge(color, 1, Integer::sum);
            }
        }
        int points = 0;
        int remainder = 0;
        for (Map.Entry<TileColor, Integer> entry : counts.entrySet()) {
            int sameColorSets = entry.getValue() / 4;
            points += sameColorSets * 4;
            remainder += entry.getValue() % 4;
        }
        points += (remainder / 4) * 2;
        return points;
    }

    private int calculateSkeletonPoints(List<Tile> tiles) {
        int largeUpper = 0;
        int largeLower = 0;
        int smallUpper = 0;
        int smallLower = 0;
        for (Tile tile : tiles) {
            if (tile instanceof SkeletonTile) {
                SkeletonTile skeletonTile = (SkeletonTile) tile;
                if (skeletonTile.getSize() == SkeletonSize.MEGALOS) {
                    if (skeletonTile.isUpperPart()) {
                        largeUpper++;
                    } else {
                        largeLower++;
                    }
                } else {
                    if (skeletonTile.isUpperPart()) {
                        smallUpper++;
                    } else {
                        smallLower++;
                    }
                }
            }
        }
        int completeLarge = Math.min(largeUpper, largeLower);
        int completeSmall = Math.min(smallUpper, smallLower);
        int families = Math.min(completeLarge / 2, completeSmall);
        completeLarge -= families * 2;
        completeSmall -= families;
        return families * 6 + completeLarge + completeSmall;
    }

    private int calculateAmphoraPoints(List<Tile> tiles) {
        Map<TileColor, Integer> counts = new EnumMap<>(TileColor.class);
        for (Tile tile : tiles) {
            if (tile.getCategory() == TileCategory.AMFOREIS) {
                TileColor color = tile.getColor().orElse(TileColor.MPLE);
                counts.merge(color, 1, Integer::sum);
            }
        }
        int points = 0;
        while (countColorsWithTiles(counts) >= 3) {
            int colorsWithTiles = countColorsWithTiles(counts);
            int colorsUsed = Math.min(6, colorsWithTiles);
            decrementColors(counts, colorsUsed);
            points += amphoraSetPoints(colorsUsed);
        }
        return points;
    }

    private int countColorsWithTiles(Map<TileColor, Integer> counts) {
        int total = 0;
        for (int value : counts.values()) {
            if (value > 0) {
                total++;
            }
        }
        return total;
    }

    private void decrementColors(Map<TileColor, Integer> counts, int colorsUsed) {
        int used = 0;
        for (Map.Entry<TileColor, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > 0 && used < colorsUsed) {
                entry.setValue(entry.getValue() - 1);
                used++;
            }
            if (used == colorsUsed) {
                break;
            }
        }
    }

    private int amphoraSetPoints(int colorsUsed) {
        switch (colorsUsed) {
            case 6:
                return 6;
            case 5:
                return 4;
            case 4:
                return 2;
            case 3:
                return 1;
            default:
                return 0;
        }
    }

    private void countStatues(List<Tile> tiles, String playerId, Map<StatueType, Map<String, Integer>> statueTally) {
        for (Tile tile : tiles) {
            if (tile instanceof StatueTile) {
                StatueTile statueTile = (StatueTile) tile;
                Map<String, Integer> perPlayer = statueTally.get(statueTile.getStatueType());
                perPlayer.merge(playerId, 1, Integer::sum);
            }
        }
    }

    private void applyStatuePoints(Map<StatueType, Map<String, Integer>> statueTally, Map<String, MutableScore> scores) {
        for (Map.Entry<StatueType, Map<String, Integer>> entry : statueTally.entrySet()) {
            Map<String, Integer> perPlayer = entry.getValue();
            if (perPlayer.isEmpty()) {
                continue;
            }
            
            
            int max = perPlayer.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            int min = perPlayer.values().stream().mapToInt(Integer::intValue).min().orElse(0);
            
            if (max == 0) {
                continue;
            }
            
            long playersWithMax = perPlayer.values().stream().filter(count -> count == max).count();
            long playersWithMin = perPlayer.values().stream().filter(count -> count == min).count();
            
            // If all players have the same count, everyone gets 3 points
            if (max == min) {
                for (Map.Entry<String, Integer> playerCount : perPlayer.entrySet()) {
                    MutableScore score = scores.get(playerCount.getKey());
                    score.statuePoints += 3;
                }
                continue;
            }
            
            // Apply points based on count
            for (Map.Entry<String, Integer> playerCount : perPlayer.entrySet()) {
                MutableScore score = scores.get(playerCount.getKey());
                int count = playerCount.getValue();
                
                if (count == max) {
                    // Tied for first: share the points
                    if (playersWithMax > 1) {
                        score.statuePoints += 3;
                    } else {
                        score.statuePoints += 6;
                    }
                } else if (count == min) {
                    // Lowest count gets 0 points (unless tied for second)
                    if (playersWithMin == perPlayer.size() - playersWithMax && perPlayer.size() > 2) {
                        // This is second place (not last)
                        score.statuePoints += 3;
                    }
                } else {
                    // Middle counts get 3 points
                    score.statuePoints += 3;
                }
            }
        }
    }

    private static class MutableScore {
        int mosaicPoints;
        int skeletonPoints;
        int amphoraPoints;
        int statuePoints;
    }
}
