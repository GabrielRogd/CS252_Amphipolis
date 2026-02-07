package controller;


import java.io.*;
import java.nio.file.*;
import java.util.*;
import model.*;
import model.Character;
import view.GameView;

public class GameImplementation implements GameController, CharacterAbilityContext {

    private static final int DRAW_PER_TURN = 4;
    private final GameView view;
    private final Random random = new Random();
    private GameState gameState;
    private final Map<String, RegionType> playerPrimaryRegion = new HashMap<>();
    private String activeAbilityPlayerId;
    private Optional<RegionType> requestedRegionChoice = Optional.empty();
    private boolean abilityUsedThisTurn;
    private TurnPhase phase = TurnPhase.GAME_OVER;
    private final Map<String, ScheduledDraw> scheduledDraws = new HashMap<>();
    private boolean singlePlayerMode;
    private BasePlayer thiefPlayer;
    private boolean skipPickPhase;
    public GameImplementation(GameView view) {
        this.view = view;
    }
    @Override
    public void initializeGame(List<String> playerNames) {
        this.singlePlayerMode = playerNames.size() == 1;
        this.skipPickPhase = false;
        
        if (singlePlayerMode) {
            this.thiefPlayer = new BasePlayer("THIEF", "Thief", PlayerColor.MAURO);
            assignCharacters(thiefPlayer);
        } else {
            this.thiefPlayer = null;
        }
        List<Player> players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();
        for (int i = 0; i < playerNames.size(); i++) {
            String name = playerNames.get(i);
            PlayerColor color = colors[i];
            BasePlayer player = new BasePlayer("P" + (i + 1), name, color);
            assignCharacters(player);
            players.add(player);
        }
        Board board = new DefaultBoard();
        TileBag tileBag = new DefaultTileBag();
        TurnManager turnManager = new DefaultTurnManager();
        ScoreCalculator scoreCalculator = new DefaultScoreCalculator();
        turnManager.initialize(players);
        Player startingPlayer = players.get(random.nextInt(players.size()));
        turnManager.setStartingPlayer(startingPlayer.getId());
        tileBag.initialize();
        board.reset();
        GameState state = new DefaultGameState(players, board, tileBag, turnManager, scoreCalculator);
        state.setInitialized(true);
        state.setGameOver(false);
        state.setWinner(null);
        this.gameState = state;
        this.playerPrimaryRegion.clear();
        this.scheduledDraws.clear();
        this.abilityUsedThisTurn = false;
        this.activeAbilityPlayerId = null;
        this.requestedRegionChoice = Optional.empty();
        if (singlePlayerMode) {
            seedEntryWithLandslides(board, tileBag);
        }
        prepareNextPlayer(turnManager.getCurrentPlayer());
    }

    private void assignCharacters(BasePlayer player) {
        Character[] characters = {
                new AssistantCharacter(player.getColor()),
                new ArchaeologistCharacter(player.getColor()),
                new ExcavatorCharacter(player.getColor()),
                new ProfessorCharacter(player.getColor()),
                new ProgrammerCharacter(player.getColor())
        };
        for (Character character : characters) {
            character.assignToPlayer(player.getId());
            player.addCharacter(character);
        }
    }



    private void seedEntryWithLandslides(Board board, TileBag bag) {
        List<Tile> buffer = new ArrayList<>();
        int placed = 0;
        while (placed < 8 && !bag.isEmpty()) {
            List<Tile> draw = bag.drawTiles(1);
            if (draw.isEmpty()) {
                break;
            }
            Tile tile = draw.get(0);
            if (tile.getCategory() == TileCategory.KATOLISTHISI) {
                board.placeTile(tile);
                placed++;
            } else {
                buffer.add(tile);
            }
        }
        if (!buffer.isEmpty()) {
            bag.returnTiles(buffer);
        }
    }

    private void handleSinglePlayerLandslide(Player currentPlayer) {
        if (!singlePlayerMode) {
            return;
        }
        skipPickPhase = true;
        view.showMessage(currentPlayer.getDisplayName() + " triggered a landslide! The thief clears the board and the turn ends.");
        thiefStealAllTiles();
        phase = TurnPhase.AFTER_PICK;
    }

    private void thiefStealAllTiles() {
        if (!singlePlayerMode || thiefPlayer == null) {
            return;
        }
        int totalStolen = 0;
        for (RegionType region : RegionType.values()) {
            if (region == RegionType.EISODOS) {
                continue;
            }
            List<Tile> stolen = gameState.getBoard().drawTiles(region, Integer.MAX_VALUE);
            for (Tile tile : stolen) {
                if (!tile.isClaimed()) {
                    tile.claim(thiefPlayer.getId());
                }
                thiefPlayer.addTile(tile);
            }
            totalStolen += stolen.size();
        }
        if (totalStolen > 0) {
            view.showMessage("The thief stole " + totalStolen + " tile(s) from the excavation!");
        }
    }

    private void applyScheduledDraw(Player player) {
        ScheduledDraw scheduledDraw = scheduledDraws.remove(player.getId());
        if (scheduledDraw == null) {
            return;
        }
        int received = awardTilesToPlayer(player.getId(), scheduledDraw.region, scheduledDraw.tileCount);
        if (received > 0) {
            view.showMessage(player.getDisplayName() + " receives " + received + " programmed tile(s) from " + scheduledDraw.region);
        } else {
            view.showMessage(player.getDisplayName() + " had no tiles waiting in " + scheduledDraw.region);
        }
    }

    @Override
    public List<Tile> drawTilesFromBag() {
        requireInitialized();
        requireNotGameOver();
        requirePhase(TurnPhase.PRE_DRAW);
        Player currentPlayer = getCurrentPlayer();
        List<Tile> drawnThisTurn = new ArrayList<>();
        for (int i = 0; i < DRAW_PER_TURN && !gameState.isGameOver(); i++) {
            List<Tile> singleDraw = gameState.getTileBag().drawTiles(1);
            if (singleDraw.isEmpty()) {
                break;
            }
            Tile tile = singleDraw.get(0);
            drawnThisTurn.add(tile);
            gameState.getBoard().placeTile(tile);
            if (tile.getCategory() == TileCategory.KATOLISTHISI && singlePlayerMode) {
                handleSinglePlayerLandslide(currentPlayer);
                break;
            }
            if (gameState.getBoard().isEntryBlocked()) {
                concludeGame();
                break;
            }
        }
        if (!gameState.isGameOver() && gameState.getBoard().isEntryBlocked()) {
            concludeGame();
        }
        if (!gameState.isGameOver()) {
            phase = skipPickPhase ? TurnPhase.AFTER_PICK : TurnPhase.AFTER_DRAW;
        }
        view.renderBoard(gameState);
        return Collections.unmodifiableList(new ArrayList<>(drawnThisTurn));
    }

    @Override
    public List<Tile> pickTiles(RegionType region, int maxTiles) {
        requireInitialized();
        requireNotGameOver();
        requirePhase(TurnPhase.AFTER_DRAW);
        if (skipPickPhase) {
            throw new IllegalStateException("This turn already ended because of a landslide");
        }
        Player currentPlayer = getCurrentPlayer();
        
        if (playerPrimaryRegion.containsKey(currentPlayer.getId())) {
            throw new IllegalStateException("You have already picked tiles this turn");
        }
        
        List<Tile> tiles = gameState.getBoard().drawTiles(region, Math.min(2, maxTiles));
        tiles.forEach(tile -> {
            if (!tile.isClaimed()) {
                tile.claim(currentPlayer.getId());
            }
            currentPlayer.addTile(tile);
        });
        playerPrimaryRegion.put(currentPlayer.getId(), region);
        phase = TurnPhase.AFTER_PICK;
        view.showMessage(currentPlayer.getDisplayName() + " took " + tiles.size() + " tiles from " + region);
        view.renderBoard(gameState);
        return tiles;
    }

    @Override
    public void useCharacterPower(String characterId, Optional<RegionType> optionalTarget) {
        requireInitialized();
        requireNotGameOver();
        if (abilityUsedThisTurn) {
            throw new IllegalStateException("A character has already been used this turn");
        }
        if (skipPickPhase) {
            throw new IllegalStateException("This turn already ended because of a landslide");
        }
        requirePhase(TurnPhase.AFTER_PICK);
        Player currentPlayer = getCurrentPlayer();
        Character character = currentPlayer.getCharacters().stream()
                .filter(ch -> ch.getId().equals(characterId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown character: " + characterId));
        this.activeAbilityPlayerId = currentPlayer.getId();
        this.requestedRegionChoice = optionalTarget == null ? Optional.empty() : optionalTarget;
        character.useAbility(this);
        this.requestedRegionChoice = Optional.empty();
        this.activeAbilityPlayerId = null;
        this.abilityUsedThisTurn = true;
        this.phase = TurnPhase.AFTER_ABILITY;
        view.renderBoard(gameState);
    }

    @Override
    public List<ScoreBreakdown> calculateScores() {
        requireInitialized();
        return gameState.getScoreCalculator().calculateScores(getParticipants());
    }

    @Override
    public GameStatus getStatus() {
        requireInitialized();
        Player currentPlayer = gameState.getTurnManager().getCurrentPlayer();
        boolean canDraw = !gameState.isGameOver() && phase == TurnPhase.PRE_DRAW;
        boolean canPick = !gameState.isGameOver() && phase == TurnPhase.AFTER_DRAW && !skipPickPhase;
        boolean canUseAbility = !gameState.isGameOver()
                && phase == TurnPhase.AFTER_PICK
                && !abilityUsedThisTurn
                && !skipPickPhase;
        boolean canAdvance = !gameState.isGameOver()
                && (phase == TurnPhase.AFTER_PICK || phase == TurnPhase.AFTER_ABILITY || skipPickPhase);
        return new GameStatus(currentPlayer.getId(), canDraw, canPick, canUseAbility, canAdvance, gameState.isGameOver());
    }

    @Override
    public Player advanceTurn() {
        requireInitialized();
        requireNotGameOver();
        if (phase != TurnPhase.AFTER_PICK && phase != TurnPhase.AFTER_ABILITY) {
            throw new IllegalStateException("Finish picking tiles before ending the turn");
        }
        Player finished = getCurrentPlayer();
        clearTurnStateFor(finished);
        
        Player next = gameState.getTurnManager().advanceTurn();
        
        if (singlePlayerMode && !finished.getId().equals("THIEF")) {
            executeThiefTurn();
        }
        
        prepareNextPlayer(next);
        return next;
    }

    @Override
    public Player getCurrentPlayer() {
        requireInitialized();
        return gameState.getTurnManager().getCurrentPlayer();
    }

    @Override
    public boolean isGameOver() {
        requireInitialized();
        return gameState.isGameOver();
    }

    @Override
    public Optional<Player> checkWinner() {
        requireInitialized();
        if (!gameState.isGameOver()) {
            return Optional.empty();
        }
        if (gameState.getWinner() != null) {
            return Optional.of(gameState.getWinner());
        }
        List<ScoreBreakdown> breakdowns = calculateScores();
        Player winner = getParticipants().stream()
                .filter(player -> player.getId().equals(breakdowns.get(0).getPlayerId()))
                .findFirst()
                .orElse(null);
        gameState.setWinner(winner);
        return Optional.ofNullable(winner);
    }

    private void concludeGame() {
        gameState.setGameOver(true);
        phase = TurnPhase.GAME_OVER;
        
        // Calculate and display final scores immediately
        List<ScoreBreakdown> breakdowns = calculateScores();
        
        // Create a map of player ID to display name for the view
        Map<String, String> playerNames = new HashMap<>();
        for (Player player : getParticipants()) {
            playerNames.put(player.getId(), player.getDisplayName());
        }
        
        // Show the final ranking with proper names
        view.showWinner(breakdowns);
        
        // Show winner message
        checkWinner().ifPresent(winner -> 
            view.showMessage("Game Over! Winner: " + winner.getDisplayName())
        );
    }

    private void requireInitialized() {
        if (gameState == null || !gameState.isInitialized()) {
            throw new IllegalStateException("The game is not initialized");
        }
    }

    private void requireNotGameOver() {
        if (gameState.isGameOver()) {
            throw new IllegalStateException("The game is already over");
        }
    }

    private void requirePhase(TurnPhase expected) {
        if (phase != expected) {
            throw new IllegalStateException("Action not allowed during phase " + phase);
        }
    }

    private void prepareNextPlayer(Player player) {
        if (player == null) {
            return;
        }
        abilityUsedThisTurn = false;
        requestedRegionChoice = Optional.empty();
        activeAbilityPlayerId = null;
        skipPickPhase = false;
        playerPrimaryRegion.remove(player.getId());
        if (gameState.isGameOver()) {
            phase = TurnPhase.GAME_OVER;
            return;
        }
        applyScheduledDraw(player);
        phase = TurnPhase.PRE_DRAW;
        view.showMessage("It is " + player.getDisplayName() + "'s turn");
        view.renderBoard(gameState);
    }
    
    private void executeThiefTurn() {
        if (!singlePlayerMode || thiefPlayer == null || gameState.isGameOver()) {
            return;
        }
        
        view.showMessage("Thief's turn...");
        
        List<Tile> drawnThisTurn = new ArrayList<>();
        for (int i = 0; i < DRAW_PER_TURN && !gameState.isGameOver(); i++) {
            List<Tile> singleDraw = gameState.getTileBag().drawTiles(1);
            if (singleDraw.isEmpty()) {
                break;
            }
            Tile tile = singleDraw.get(0);
            drawnThisTurn.add(tile);
            gameState.getBoard().placeTile(tile);
            
            if (gameState.getBoard().isEntryBlocked()) {
                concludeGame();
                return;
            }
        }
        
        if (gameState.isGameOver()) {
            return;
        }
        
        int totalPicked = 0;
        for (RegionType region : RegionType.values()) {
            if (region == RegionType.EISODOS) {
                continue;
            }
            
            int available = gameState.getBoard().getRegions().get(region).size();
            if (available > 0) {
                List<Tile> picked = gameState.getBoard().drawTiles(region, Math.min(2, available));
                for (Tile tile : picked) {
                    if (!tile.isClaimed()) {
                        tile.claim(thiefPlayer.getId());
                    }
                    thiefPlayer.addTile(tile);
                }
                totalPicked += picked.size();
                break;
            }
        }
        
        if (totalPicked > 0) {
            view.showMessage("Thief picked " + totalPicked + " tile(s).");
        }
        
        view.renderBoard(gameState);
        view.updateTimer(60); // Reset timer to 60 seconds after thief turn
    }

    private void clearTurnStateFor(Player player) {
        playerPrimaryRegion.remove(player.getId());
    }
    @Override
    public String getActivePlayerId() {
        return activeAbilityPlayerId;
    }
    @Override
    public Optional<RegionType> getRequestedRegionChoice() {
        return requestedRegionChoice;
    }
    @Override
    public Optional<RegionType> getPrimaryRegionForPlayer(String playerId) {
        return Optional.ofNullable(playerPrimaryRegion.get(playerId));
    }
    @Override
    public int awardTilesToPlayer(String playerId, RegionType region, int maxTiles) {
        Player player = findPlayer(playerId);
        List<Tile> tiles = gameState.getBoard().drawTiles(region, maxTiles);
        tiles.forEach(tile -> {
            if (!tile.isClaimed()) {
                tile.claim(player.getId());
            }
            player.addTile(tile);
        });
        return tiles.size();
    }

    @Override
    public List<RegionSummary> getRegionSummaries() {
        List<RegionSummary> summaries = new ArrayList<>();
        gameState.getBoard().getRegions().forEach((region, boardRegion) ->
                summaries.add(new SimpleRegionSummary(region, boardRegion.size(), boardRegion.getCapacity())));
        return Collections.unmodifiableList(summaries);
    }

    private Player findPlayer(String playerId) {
        return gameState.getPlayers().stream()
                .filter(player -> player.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown player: " + playerId));
    }

    private List<Player> getParticipants() {
        List<Player> participants = new ArrayList<>(gameState.getPlayers());
        if (singlePlayerMode && thiefPlayer != null) {
            participants.add(thiefPlayer);
        }
        return participants;
    }

    private static class SimpleRegionSummary implements RegionSummary {
        private final RegionType region;
        private final int available;
        private final int capacity;

        SimpleRegionSummary(RegionType region, int available, int capacity) {
            this.region = region;
            this.available = available;
            this.capacity = capacity;
        }

        @Override
        public RegionType region() {
            return region;
        }

        @Override
        public int availableTiles() {
            return available;
        }

        @Override
        public int capacity() {
            return capacity;
        }
    }

    /** Simple record to remember pending automated draws. */
    private static class ScheduledDraw implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final RegionType region;
        private final int tileCount;

        ScheduledDraw(RegionType region, int tileCount) {
            this.region = region;
            this.tileCount = tileCount;
        }
    }

    /** Serializable container for the entire controller state. */
    private static class GameSnapshot implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final GameState gameState;
        private final Map<String, RegionType> playerPrimaryRegion;
        private final String activeAbilityPlayerId;
        private final RegionType requestedRegionChoice;
        private final boolean abilityUsedThisTurn;
        private final TurnPhase phase;
        private final Map<String, ScheduledDraw> scheduledDraws;
        private final boolean singlePlayerMode;
        private final BasePlayer thiefPlayer;
        private final boolean skipPickPhase;

        GameSnapshot(GameState gameState,
                     Map<String, RegionType> playerPrimaryRegion,
                     String activeAbilityPlayerId,
                     RegionType requestedRegionChoice,
                     boolean abilityUsedThisTurn,
                     TurnPhase phase,
                     Map<String, ScheduledDraw> scheduledDraws,
                     boolean singlePlayerMode,
                     BasePlayer thiefPlayer,
                     boolean skipPickPhase) {
            this.gameState = gameState;
            this.playerPrimaryRegion = playerPrimaryRegion;
            this.activeAbilityPlayerId = activeAbilityPlayerId;
            this.requestedRegionChoice = requestedRegionChoice;
            this.abilityUsedThisTurn = abilityUsedThisTurn;
            this.phase = phase;
            this.scheduledDraws = scheduledDraws;
            this.singlePlayerMode = singlePlayerMode;
            this.thiefPlayer = thiefPlayer;
            this.skipPickPhase = skipPickPhase;
        }
    }

    /**
     * Five phases of a turn.
     */
    private enum TurnPhase {
        /** Preparing to draw tiles */
        PRE_DRAW,

        /** After new tiles were placed on the board */
        AFTER_DRAW,

        /** After the player picked tiles */
        AFTER_PICK,

        /** After an optional character power */
        AFTER_ABILITY,

        /** Game over state */
        GAME_OVER
    }

    @Override
    public void scheduleFutureDraw(String playerId, RegionType region, int tileCount) {
        requireInitialized();
        Player player = findPlayer(playerId);
        scheduledDraws.put(playerId, new ScheduledDraw(region, tileCount));
        view.showMessage(player.getDisplayName() + " scheduled a future draw from " + region);
    }

    @Override
    public void saveGame(Path targetPath) throws IOException {
        requireInitialized();
        GameSnapshot snapshot = new GameSnapshot(
                gameState,
                new HashMap<>(playerPrimaryRegion),
                activeAbilityPlayerId,
                requestedRegionChoice.orElse(null),
                abilityUsedThisTurn,
                phase,
                new HashMap<>(scheduledDraws),
                singlePlayerMode,
                thiefPlayer,
                skipPickPhase
        );
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(targetPath))) {
            output.writeObject(snapshot);
        }
        view.showMessage("Game saved to " + targetPath);
    }

    @Override
    public void loadGame(Path sourcePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(sourcePath))) {
            GameSnapshot snapshot = (GameSnapshot) input.readObject();
            this.gameState = snapshot.gameState;
            this.playerPrimaryRegion.clear();
            this.playerPrimaryRegion.putAll(snapshot.playerPrimaryRegion);
            this.activeAbilityPlayerId = snapshot.activeAbilityPlayerId;
            this.requestedRegionChoice = Optional.ofNullable(snapshot.requestedRegionChoice);
            this.abilityUsedThisTurn = snapshot.abilityUsedThisTurn;
            this.phase = snapshot.phase;
            this.scheduledDraws.clear();
            this.scheduledDraws.putAll(snapshot.scheduledDraws);
            this.singlePlayerMode = snapshot.singlePlayerMode;
            this.thiefPlayer = snapshot.thiefPlayer;
            this.skipPickPhase = snapshot.skipPickPhase;
            view.renderBoard(gameState);
            view.showMessage("Game loaded successfully from " + sourcePath);
        }
    }
}
