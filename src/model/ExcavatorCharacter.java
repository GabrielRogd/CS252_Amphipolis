package model;

/**
 * Excavator ability: take up to two more tiles from the region chosen earlier this turn.
 */
public class ExcavatorCharacter extends AbstractCharacter {

    public ExcavatorCharacter(PlayerColor color) {
        super(color.name() + "-EXCAVATOR", "Excavator", "Take up to 2 additional tiles from your original region.", color);
    }

    @Override
    protected void performAbility(CharacterAbilityContext context) {
        String playerId = context.getActivePlayerId();
        RegionType primary = context.getPrimaryRegionForPlayer(playerId)
                .orElseThrow(() -> new IllegalStateException("Excavator requires that the player has already picked a region."));
        int taken = context.awardTilesToPlayer(playerId, primary, 2);
        if (taken == 0) {
            throw new IllegalStateException("Excavator could not collect any tiles.");
        }
    }
}
