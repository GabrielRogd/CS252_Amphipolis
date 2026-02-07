package model;

/**
 * Professor ability: collect one tile from each other region.
 */
public class ProfessorCharacter extends AbstractCharacter {

    public ProfessorCharacter(PlayerColor color) {
        super(color.name() + "-PROFESSOR", "Professor", "Take 1 tile from every other region.", color);
    }

    @Override
    protected void performAbility(CharacterAbilityContext context) {
        String playerId = context.getActivePlayerId();
        RegionType primary = context.getPrimaryRegionForPlayer(playerId).orElse(null);
        int collected = 0;
        for (RegionType region : RegionType.values()) {
            if (region == RegionType.EISODOS || region == primary) {
                continue;
            }
            collected += context.awardTilesToPlayer(playerId, region, 1);
        }
        if (collected == 0) {
            throw new IllegalStateException("Professor found no tiles in other regions.");
        }
    }
}
