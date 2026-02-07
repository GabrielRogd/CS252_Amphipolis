package model;

/**
 * Base character implementation.
 */
public abstract class AbstractCharacter implements Character {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String displayName;
    private final String description;
    private final PlayerColor color;
    private String ownerPlayerId;
    private boolean available = true;

    /**
     * Create a character card.
     * @param id character identifier
     * @param displayName character name
     * @param description what the ability does
     * @param color which player color gets this character
     */
    protected AbstractCharacter(String id, String displayName, String description, PlayerColor color) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.color = color;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public PlayerColor getColor() {
        return color;
    }

    @Override
    public void assignToPlayer(String playerId) {
        if (ownerPlayerId != null) {
            throw new IllegalStateException("This character is already assigned to a player");
        }
        this.ownerPlayerId = playerId;
    }

    @Override
    public String getOwnerPlayerId() {
        return ownerPlayerId;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public final void useAbility(CharacterAbilityContext context) {
        if (ownerPlayerId == null) {
            throw new IllegalStateException("Character needs player assignment first");
        }
        if (!available) {
            throw new IllegalStateException("Character ability has already been used");
        }
        performAbility(context);
        this.available = false;
    }

    /**
     * Implements the character's special ability.
     * Subclasses override this to define their specific behavior.
     *
     * @param context game context for ability execution
     */
    protected abstract void performAbility(CharacterAbilityContext context);

    @Override
    public void reset() {
        this.available = true;
    }
}
