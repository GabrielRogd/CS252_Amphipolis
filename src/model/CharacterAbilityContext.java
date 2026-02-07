package model;

import java.util.List;
import java.util.Optional;

/**
 * Small set of helpers a character power can call without knowing the controller details.
 */
public interface CharacterAbilityContext {

    /**
     * @return the identifier of the player currently resolving an ability
     */
    String getActivePlayerId();

    /**
     * Region choice the player picked for this ability, if any.
     *
     * @return optional region selection
     */
    Optional<RegionType> getRequestedRegionChoice();

    /**
     * Returns the region that the invoking player selected during the pick phase, if any.
     *
     * @param playerId player identifier
     * @return optional region that was previously selected
     */
    Optional<RegionType> getPrimaryRegionForPlayer(String playerId);

    /**
     * Moves up to maxTiles from the given region directly to the player.
     *
     * @param playerId owner of the character
     * @param region region to draw from
     * @param maxTiles positive maximum amount to transfer
     * @return the actual number of transferred tiles
     */
    int awardTilesToPlayer(String playerId, RegionType region, int maxTiles);

    /**
     * Gets tile counts for each region.
     *
     * @return list of region records with available tile counts
     */
    List<RegionSummary> getRegionSummaries();

    /**
     * Schedules extra tiles from a region at the start of the player's next turn.
     *
     * @param playerId player that will receive the future benefit
     * @param region region to draw from in the future
     * @param tileCount amount to draw in the future (positive)
     */
    void scheduleFutureDraw(String playerId, RegionType region, int tileCount);

    /**
     * Small record for region capacity and availability.
     */
    interface RegionSummary {
        RegionType region();
        int availableTiles();
        int capacity();
    }
}
