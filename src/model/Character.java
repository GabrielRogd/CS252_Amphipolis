package model;

import java.io.Serializable;

/**
 * A character ability card a player can use once per game.
 */
public interface Character extends Serializable {

    /**
     * Get the unique ID of this character.
     *
     * @return character ID
     */
    String getId();

    /**
     * Get the display name of this character.
     *
     * @return character name
     */
    String getDisplayName();

    /**
     * Get a description of this character's ability.
     *
     * @return ability description
     */
    String getDescription();

    /**
     * Get the color associated with this card.
     *
     * @return player color
     */
    PlayerColor getColor();

    /**
     * Assign this character to a player.
     *
     * @param playerId the player's ID
     */
    void assignToPlayer(String playerId);

    /**
     * Get the owner of this character.
     *
     * @return owner player ID, null if not assigned
     */
    String getOwnerPlayerId();

    /**
     * Check if this character's ability is available.
     *
     * @return true if not used this turn
     */
    boolean isAvailable();

    /**
     * Execute this character's special ability.
     *
     * @param context provides access to game state for the ability
     */
    void useAbility(CharacterAbilityContext context);

    /**
     * Reset this character for the next game.
     */
    void reset();
}
