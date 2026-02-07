package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Mutable player implementation with tiles and character cards.
 */
public class BasePlayer implements Player {

    private static final long serialVersionUID = 0;

    private final String id;
    private final String displayName;
    private final PlayerColor color;
    private final List<Tile> collectedTiles = new ArrayList<>();
    private final List<Character> characters = new ArrayList<>();

    /**
     * Create a player.
     * @param id unique player identifier
     * @param displayName name to show in UI
     * @param color player color
     */
    public BasePlayer(String id, String displayName, PlayerColor color) {
        this.id = id;
        this.displayName = displayName;
        this.color = Objects.requireNonNull(color, "color");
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
    public PlayerColor getColor() {
        return color;
    }

    @Override
    public void addTile(Tile tile) {
        Objects.requireNonNull(tile, "tile");
        collectedTiles.add(tile);
    }

    @Override
    public List<Tile> getCollectedTiles() {
        return Collections.unmodifiableList(new ArrayList<>(collectedTiles));
    }

    @Override
    public List<Character> getCharacters() {
        return Collections.unmodifiableList(new ArrayList<>(characters));
    }

    @Override
    public void addCharacter(Character character) {
        Objects.requireNonNull(character, "character");
        characters.add(character);
    }

    @Override
    public void reset() {
        collectedTiles.clear();
        characters.forEach(Character::reset);
    }
}
