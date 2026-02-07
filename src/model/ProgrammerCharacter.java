package model;

/**
 * Programmer ability: schedule a future draw of two tiles from a chosen region.
 */
public class ProgrammerCharacter extends AbstractCharacter {

    public ProgrammerCharacter(PlayerColor color) {
        super(color.name() + "-PROGRAMMER", "Programmer", "Choose a region to automatically draw 2 tiles from at the start of your next turn.", color);
    }

    @Override
    protected void performAbility(CharacterAbilityContext context) {
        String playerId = context.getActivePlayerId();
        RegionType region = context.getRequestedRegionChoice()
                .filter(target -> target != RegionType.EISODOS)
                .orElseThrow(() -> new IllegalStateException("Programmer requires selecting a non-entry region."));
        context.scheduleFutureDraw(playerId, region, 2);
    }
}
