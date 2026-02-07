package model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Assistant ability: take one tile from any region with available tiles.
 */
public class AssistantCharacter extends AbstractCharacter {

    private static final Set<RegionType> VALID_REGIONS = EnumSet.complementOf(EnumSet.of(RegionType.EISODOS));

    public AssistantCharacter(PlayerColor color) {
        super(color.name() + "-ASSISTANT", "Assistant", "Take 1 tile from any region.", color);
    }

    @Override
    protected void performAbility(CharacterAbilityContext context) {
        String playerId = context.getActivePlayerId();
        RegionType region = CharacterAbilityHelper.requireRegion(
                context,
                VALID_REGIONS::contains,
                "No valid region with tiles exists for the Assistant.");
        int taken = context.awardTilesToPlayer(playerId, region, 1);
        if (taken == 0) {
            throw new IllegalStateException("Assistant could not collect any tiles.");
        }
    }
}
