package model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Archaeologist ability: take up to two tiles from a different region than the one picked earlier.
 */
public class ArchaeologistCharacter extends AbstractCharacter {

    private static final Set<RegionType> VALID_REGIONS = EnumSet.complementOf(EnumSet.of(RegionType.EISODOS));

    public ArchaeologistCharacter(PlayerColor color) {
        super(color.name() + "-ARCHAEOLOGIST", "Archaeologist", "Take up to 2 tiles from a different region than your earlier pick.", color);
    }

    @Override
    protected void performAbility(CharacterAbilityContext context) {
        String playerId = context.getActivePlayerId();
        RegionType primary = context.getPrimaryRegionForPlayer(playerId)
                .orElseThrow(() -> new IllegalStateException("Archaeologist requires that the player has already picked a region."));
        RegionType region = CharacterAbilityHelper.requireRegion(
                context,
                target -> VALID_REGIONS.contains(target) && target != primary,
                "No alternative region has tiles for the Archaeologist.");
        int taken = context.awardTilesToPlayer(playerId, region, 2);
        if (taken == 0) {
            throw new IllegalStateException("Archaeologist could not collect tiles.");
        }
    }
}
