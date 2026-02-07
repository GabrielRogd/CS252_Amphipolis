package view;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GrayFilter;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import controller.GameController;
import model.BoardRegion;
import model.Character;
import model.CharacterAbilityContext.RegionSummary;
import model.GameState;
import model.Player;
import model.RegionType;
import model.ScoreBreakdown;
import model.SkeletonSize;
import model.SkeletonTile;
import model.StatueTile;
import model.StatueType;
import model.Tile;
import model.TileCategory;
import model.TileColor;

/**
 * Main Swing GUI for Amphipolis. Handles board display, player info, character abilities, and controls.
 */
public class Swing implements GameView {

    private static final int SLOT_SIZE = 100;
    private static final int SLOT_ROUNDING = 16;
    private static final int SLOT_PREVIEW_SIZE = 36;
    private static final int ABILITY_CARD_WIDTH = 75;
    private static final int ABILITY_CARD_HEIGHT = 100;
    private static final int COLLECTION_TILE_SIZE = 40;
    private static final int SIDEBAR_WIDTH = 220;
    private static final int MIN_BOARD_WIDTH = 700;
    private static final int MIN_BOARD_HEIGHT = 480;
    private static final List<String> DEFAULT_PLAYER_NAMES =
            Collections.unmodifiableList(Arrays.asList("Player 1", "Player 2", "Player 3", "Player 4"));

    private GameController controller;
    private final JFrame frame;
    private final JLabel activePlayerLabel;
    private final JLabel bagCountLabel;
    private final JLabel timerLabel;
    private final BoardCanvas boardCanvas;
    private final JComboBox<String> abilityCombo;
    private final JButton abilityButton;
    private final JButton drawButton;
    private final JButton endTurnButton;
    private final JButton pickMosaicButton;
    private final JButton pickStatueButton;
    private final JButton pickAmphoraButton;
    private final JButton pickSkeletonButton;
    private final JButton regionButton;
    private final JButton scoreButton;
    private final Map<String, ImageIcon> iconCache = new HashMap<>();
    private final Map<String, ImageIcon> scaledIconCache = new HashMap<>();
    private final JPanel abilityCardsPanel;
    private final JPanel collectionPanel;
    private final JTextArea logArea;
    private final AudioManager audioManager;
    private final Timer turnTimer;
    private GameState latestState;
    private boolean gameInitialized;
    private String selectedCharacterId;
    private String timerPlayerId;
    private int timerSecondsRemaining;
    private boolean soundEnabled = true;


    public Swing() {
        this.frame = new JFrame("Amphipolis");
        this.activePlayerLabel = new JLabel("—", SwingConstants.CENTER);
        this.bagCountLabel = new JLabel("Bag: 0");
        this.timerLabel = new JLabel("Timer: —", SwingConstants.CENTER);
        this.boardCanvas = new BoardCanvas(this::handleRegionClick);
        this.abilityCombo = new JComboBox<>();
        this.abilityButton = new JButton("Use Character");
        this.drawButton = new JButton("Draw Tiles");
        this.endTurnButton = new JButton("End turn");
        this.pickMosaicButton = new JButton("Mosaics");
        this.pickStatueButton = new JButton("Statues");
        this.pickAmphoraButton = new JButton("Amphorae");
        this.pickSkeletonButton = new JButton("Skeletons");
        this.regionButton = new JButton("Choose Region");
        this.scoreButton = new JButton("Show scores");
        this.abilityCardsPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        this.abilityCardsPanel.setOpaque(false);
        this.collectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        this.collectionPanel.setOpaque(false);
        this.logArea = new JTextArea(5, 32);
        this.logArea.setEditable(false);
        this.logArea.setLineWrap(true);
        this.logArea.setWrapStyleWord(true);
        this.audioManager = new ClipAudioManager();
        this.turnTimer = new Timer(1000, e -> tickTurnTimer());
        this.turnTimer.setRepeats(true);
        initializeUi();
        wireActions();
    }

    public void attachController(GameController controller) {
        this.controller = Objects.requireNonNull(controller, "controller");
    }

    public void bindController(GameController controller) {
        attachController(controller);
        if (!gameInitialized) {
            SwingUtilities.invokeLater(this::requestNewGame);
        }
    }

    public void setVisible(boolean visible) {
        frame.setVisible(visible);
    }

    private void initializeUi() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.setMinimumSize(new Dimension(850, 850));
        frame.setPreferredSize(new Dimension(850, 850));
        frame.setJMenuBar(buildMenuBar());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 0, 10));
        activePlayerLabel.setFont(activePlayerLabel.getFont().deriveFont(Font.BOLD, 18f));
        header.add(timerLabel, BorderLayout.WEST);
        header.add(activePlayerLabel, BorderLayout.CENTER);
        header.add(bagCountLabel, BorderLayout.EAST);
        frame.add(header, BorderLayout.NORTH);

        frame.add(boardCanvas, BorderLayout.CENTER);
        frame.add(buildSidebar(), BorderLayout.EAST);
        frame.add(buildCollectionStrip(), BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                audioManager.shutdown();
            }
        });
    }

    private javax.swing.JMenuBar buildMenuBar() {
        javax.swing.JMenuBar menuBar = new javax.swing.JMenuBar();
        
        javax.swing.JMenu fileMenu = new javax.swing.JMenu("Game");
        
        javax.swing.JMenuItem newGameItem = new javax.swing.JMenuItem("New Game");
        newGameItem.addActionListener(e -> requestNewGame());
        javax.swing.JMenuItem saveItem = new javax.swing.JMenuItem("Save");
        saveItem.addActionListener(e -> safeSaveGame());
        
        javax.swing.JMenuItem loadItem = new javax.swing.JMenuItem("Load");
        loadItem.addActionListener(e -> safeLoadGame());
        
        javax.swing.JMenuItem scoresItem = new javax.swing.JMenuItem("Show Scores");
        scoresItem.addActionListener(e -> safeShowScores());
        
        javax.swing.JCheckBoxMenuItem soundItem = new javax.swing.JCheckBoxMenuItem("Sound", soundEnabled);
        soundItem.addActionListener(e -> {
            soundEnabled = soundItem.getState();
            audioManager.setSoundEnabled(soundEnabled);
        });
        
        javax.swing.JMenuItem exitItem = new javax.swing.JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newGameItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.add(scoresItem);
        fileMenu.addSeparator();
        fileMenu.add(soundItem);
        fileMenu.add(exitItem);
        
        menuBar.add(fileMenu);
        
        return menuBar;
    }

    private JPanel buildSidebar() {
        // Right sidebar with player info and controls
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 24, 18));
        sidebar.setBackground(new Color(245, 246, 250));

        activePlayerLabel.setFont(activePlayerLabel.getFont().deriveFont(Font.BOLD, 22f));
        activePlayerLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        activePlayerLabel.setForeground(new Color(55, 62, 84));
        timerLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        timerLabel.setForeground(new Color(120, 128, 148));
        bagCountLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        bagCountLabel.setForeground(new Color(120, 128, 148));

        JLabel abilityHeader = new JLabel("Use Character");
        abilityHeader.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        abilityHeader.setFont(abilityHeader.getFont().deriveFont(Font.BOLD, 14f));
        abilityHeader.setForeground(new Color(87, 95, 117));
        abilityCombo.setVisible(false);

        abilityCardsPanel.setOpaque(false);
        abilityCardsPanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        abilityButton.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        abilityButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        abilityButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 0, 12));
        buttonPanel.setOpaque(false);
        stylePrimaryButton(drawButton);
        stylePrimaryButton(endTurnButton);
        buttonPanel.add(drawButton);
        buttonPanel.add(endTurnButton);

        JPanel secondaryPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        secondaryPanel.setOpaque(false);
        styleSecondaryButton(scoreButton);
        styleSecondaryButton(regionButton);
        styleSecondaryButton(pickMosaicButton);
        styleSecondaryButton(pickStatueButton);
        styleSecondaryButton(pickAmphoraButton);
        styleSecondaryButton(pickSkeletonButton);
        secondaryPanel.add(scoreButton);
        secondaryPanel.add(regionButton);
        secondaryPanel.add(pickMosaicButton);
        secondaryPanel.add(pickStatueButton);
        secondaryPanel.add(pickAmphoraButton);
        secondaryPanel.add(pickSkeletonButton);
        secondaryPanel.setVisible(false);
        /* 
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(logArea.getFont().deriveFont(Font.PLAIN, 11f));
        logArea.setOpaque(false);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setOpaque(false);
        logScroll.getViewport().setOpaque(false);
        logScroll.setBorder(BorderFactory.createTitledBorder("Activity")); // Verbose logging - for debug purposes
        logScroll.setPreferredSize(new Dimension(0, 80));*/

        sidebar.add(activePlayerLabel);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(timerLabel);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(bagCountLabel);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(abilityHeader);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(abilityCardsPanel);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(abilityButton);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(buttonPanel);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(secondaryPanel);
        sidebar.add(Box.createVerticalGlue());
        //sidebar.add(logScroll);

        return sidebar;
    }

    private void stylePrimaryButton(JButton button) {
        button.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBackground(new Color(87, 111, 230));
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    private void styleSecondaryButton(JButton button) {
        button.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 212, 220)));
        button.setForeground(new Color(120, 128, 148));
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 11f));
    }

    private javax.swing.border.Border createAbilityBorder(boolean available, boolean selected) {
        Color stroke;
        if (!available) {
            stroke = new Color(200, 204, 212);  // Gray for used cards
        } else if (selected) {
            stroke = new Color(87, 111, 230);   // Blue when selected
        } else {
            stroke = new Color(150, 120, 90);   // Brown default
        }
        int thickness = selected ? 3 : 1;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(stroke, thickness),
                BorderFactory.createEmptyBorder(4, 4, 4, 4));
    }

    private void startTurnTimer(String playerId) {
        timerPlayerId = playerId;
        timerSecondsRemaining = 60;
        updateTimerLabel();
        if (!turnTimer.isRunning()) {
            turnTimer.start();
        }
    }

    private void stopTurnTimer() {
        timerPlayerId = null;
        timerSecondsRemaining = 0;
        turnTimer.stop();
        timerLabel.setText("Timer: —");
    }

    private void tickTurnTimer() {
        if (timerPlayerId == null) {
            return;
        }
        timerSecondsRemaining = Math.max(0, timerSecondsRemaining - 1);
        updateTimerLabel();
        if (timerSecondsRemaining == 0) {
            turnTimer.stop();
            showMessage("Timer expired! Auto-ending turn.");
            // Simulate user clicking the "End turn" button
            SwingUtilities.invokeLater(() -> endTurnButton.doClick());
        }
    }

    private void updateTimerLabel() {
        timerLabel.setText("Timer: " + Math.max(0, timerSecondsRemaining) + "s");
    }

    private JComponent buildCollectionStrip() {
        JPanel strip = new JPanel(new BorderLayout());
        strip.setBorder(BorderFactory.createTitledBorder("Collection"));
        strip.setBackground(new Color(250, 248, 244));
        JScrollPane scrollPane = new JScrollPane(collectionPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(new Color(250, 248, 244));
        strip.add(scrollPane, BorderLayout.CENTER);
        return strip;
    }

    private void wireActions() {
        drawButton.addActionListener(e -> safeDraw());
        endTurnButton.addActionListener(e -> safeAdvanceTurn());
        abilityButton.addActionListener(e -> safeUseAbility());
        pickMosaicButton.addActionListener(e -> safePick(RegionType.MOSAIKA));
        pickStatueButton.addActionListener(e -> safePick(RegionType.AGALMATA));
        pickAmphoraButton.addActionListener(e -> safePick(RegionType.AMFOREIS));
        pickSkeletonButton.addActionListener(e -> safePick(RegionType.SKELETOS));
        regionButton.addActionListener(e -> {
            List<RegionSummary> summaries = getAvailableRegions();
            if (summaries.isEmpty()) {
                showMessage("No regions are available right now.");
                return;
            }
            RegionType choice = promptRegionSelection(summaries);
            if (choice != null) {
                safePick(choice);
            }
        });
        scoreButton.addActionListener(e -> safeShowScores());
    }

    private void requestNewGame() {
        if (!ensureController()) {
            return;
        }
        List<String> playerNames = selectGameMode();
        if (playerNames == null || playerNames.isEmpty()) {
            return;
        }
        runSafelyVoid(() -> {
            controller.initializeGame(playerNames);
            gameInitialized = true;
        });
    }

    private List<String> selectGameMode() {
        Object[] options = {"1 Player (not 100% reliable)", "4 Players"};
        int choice = JOptionPane.showOptionDialog(frame,
            "Choose player count",
            "New Game",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == JOptionPane.CLOSED_OPTION || choice < 0) {
            return null;
        }
        if (choice == 0) {
            return Collections.singletonList(DEFAULT_PLAYER_NAMES.get(0));
        }
        return new ArrayList<>(DEFAULT_PLAYER_NAMES);
    }

    private void handleRegionClick(RegionType regionType) {
        if (regionType == RegionType.EISODOS) {
            showMessage("Landslides cannot be collected directly.");
            return;
        }
        safePick(regionType);
    }

    private void safeDraw() {
        if (!ensureController()) {
            return;
        }
        runSafelyVoid(() -> controller.drawTilesFromBag());
    }

    private void safePick(RegionType regionType) {
        if (regionType == null) {
            return;
        }
        if (regionType == RegionType.EISODOS) {
            showMessage("You cannot collect from the entry.");
            return;
        }
        if (!ensureController()) {
            return;
        }
        runSafelyVoid(() -> controller.pickTiles(regionType, 2));
    }

    private void safeAdvanceTurn() {
        if (!ensureController()) {
            return;
        }
        runSafelyVoid(controller::advanceTurn);
    }

    private void safeUseAbility() {
        String abilityId = selectedCharacterId;
        if (abilityId == null) {
            Object comboSelected = abilityCombo.getSelectedItem();
            abilityId = comboSelected == null ? null : comboSelected.toString();
        }
        if (abilityId == null) {
            showMessage("No characters are available right now.");
            return;
        }
        Optional<RegionType> target = Optional.empty();
        if (requiresRegionChoice(abilityId)) {
            RegionType region = promptRegionSelection(getAvailableRegions());
            target = Optional.ofNullable(region);
        }
        if (!ensureController()) {
            return;
        }
        Optional<RegionType> finalTarget = target;
        final String abilityToUse = abilityId;
        runSafelyVoid(() -> controller.useCharacterPower(abilityToUse, finalTarget));
    }

    private List<RegionSummary> getAvailableRegions() {
        if (latestState == null) {
            return Collections.emptyList();
        }
        List<RegionSummary> summaries = new ArrayList<>();
        latestState.getBoard().getRegions().forEach((regionType, boardRegion) ->
                summaries.add(new SimpleRegionSummary(regionType, boardRegion.size(), boardRegion.getCapacity())));
        return summaries;
    }

    private boolean requiresRegionChoice(String abilityId) {
        return abilityId.contains("ASSISTANT")
                || abilityId.contains("ARCHAEOLOGIST")
                || abilityId.contains("EXCAVATOR")
                || abilityId.contains("PROFESSOR")
                || abilityId.contains("PROGRAMMER");
    }

    private void safeSaveGame() {
        if (!ensureController()) {
            return;
        }
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Save Game");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Amphipolis Save File", "amphipolis"));
        
        if (fileChooser.showSaveDialog(frame) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".amphipolis")) {
                file = new java.io.File(file.getAbsolutePath() + ".amphipolis");
            }
            Path targetPath = file.toPath();
            try {
                controller.saveGame(targetPath);
                showMessage("Game saved successfully!");
            } catch (Exception ex) {
                showError("Unable to save: " + ex.getMessage(), ex);
            }
        }
    }

    private void safeLoadGame() {
        if (!ensureController()) {
            return;
        }
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Load Game");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Amphipolis Save File", "amphipolis"));
        if (fileChooser.showOpenDialog(frame) == javax.swing.JFileChooser.APPROVE_OPTION) {
            Path sourcePath = fileChooser.getSelectedFile().toPath();
            try {
                controller.loadGame(sourcePath);
                showMessage("Game loaded successfully!");
                gameInitialized = true;
            } catch (Exception ex) {
                showError("Unable to load: " + ex.getMessage(), ex);
            }
        }
    }

    private void safeShowScores() {
        if (!ensureController()) {
            return;
        }
        runSafely(() -> {
            List<ScoreBreakdown> scores = controller.calculateScores();
            boolean isGameOver = controller.isGameOver();
            if (isGameOver) {
                showWinner(scores);
            } else {
                showScores(scores);
            }
            return null;
        });
    }
    
    /**
     * Show current scores during gameplay (mid-game).
     */
    private void showScores(List<ScoreBreakdown> scores) {
        if (scores == null || scores.isEmpty()) {
            return;
        }
        
        // Build player ID to display name mapping
        Map<String, String> playerNames = new HashMap<>();
        if (latestState != null && latestState.getPlayers() != null) {
            for (Player player : latestState.getPlayers()) {
                playerNames.put(player.getId(), player.getDisplayName());
            }
        }
        
        // Include the thief in solo mode if present
        if (latestState != null && latestState.getPlayers().size() == 1) {
            for (ScoreBreakdown score : scores) {
                if (score.getPlayerId().equals("THIEF")) {
                    playerNames.put("THIEF", "Thief");
                    break;
                }
            }
        }
        
        StringBuilder builder = new StringBuilder("Current Standings:\n\n");
        int rank = 1;
        for (ScoreBreakdown breakdown : scores) {
            String displayName = playerNames.getOrDefault(breakdown.getPlayerId(), breakdown.getPlayerId());
            builder.append(String.format("%d. %s: %d points\n", 
                    rank++,
                    displayName,
                    breakdown.getTotalPoints()));
            builder.append(String.format("   Mosaics: %d, Skeletons: %d, Amphorae: %d, Statues: %d\n\n",
                    breakdown.getMosaicPoints(),
                    breakdown.getSkeletonPoints(),
                    breakdown.getAmphoraPoints(),
                    breakdown.getStatuePoints()));
        }
        
        String text = builder.toString();
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(frame, text, "Current Scores", JOptionPane.INFORMATION_MESSAGE));
    }

    private boolean ensureController() {
        if (controller == null) {
            showMessage("The controller has not been attached yet.");
            return false;
        }
        return true;
    }

    private <T> T runSafely(ControllerAction<T> action) {
        try {
            return action.execute();
        } catch (Exception ex) {
            showError(ex.getMessage(), ex);
            return null;
        }
    }

    private void runSafelyVoid(VoidControllerAction action) {
        try {
            action.execute();
        } catch (Exception ex) {
            showError(ex.getMessage(), ex);
        }
    }

    @Override
    public void renderBoard(GameState state) {
        SwingUtilities.invokeLater(() -> {
            latestState = state;
            updateBoardPanels(state);
            updatePlayerInfo(state);
            refreshAbilityCombo(state);
        });
    }

    private void updateBoardPanels(GameState state) {
        if (state == null) {
            return;
        }
        state.getBoard().getRegions().forEach((type, region) ->
                boardCanvas.updateRegion(type, region.size(), region.getCapacity(), previewIconForRegion(region)));
        bagCountLabel.setText("Bag: " + state.getTileBag().remainingTileCount());
    }

    private ImageIcon previewIconForRegion(BoardRegion region) {
        List<Tile> tiles = region.getTiles();
        if (tiles.isEmpty()) {
            return null;
        }
        return iconForTile(tiles.get(tiles.size() - 1), SLOT_PREVIEW_SIZE, SLOT_PREVIEW_SIZE);
    }

    private void updatePlayerInfo(GameState state) {
        if (state == null || state.getTurnManager() == null) {
            activePlayerLabel.setText("—");
            stopTurnTimer();
            return;
        }
        Player current = state.getTurnManager().getCurrentPlayer();
        if (current != null) {
            activePlayerLabel.setText(current.getDisplayName());
            if (!Objects.equals(timerPlayerId, current.getId())) {
                startTurnTimer(current.getId());
            }
            audioManager.playForPlayer(current.getDisplayName());
            refreshCollectionPanel(current);
        } else {
            stopTurnTimer();
        }
    }

    private void refreshAbilityCombo(GameState state) {
        if (state == null || state.getTurnManager() == null) {
            abilityCombo.setModel(new DefaultComboBoxModel<>(new String[0]));
            abilityCardsPanel.removeAll();
            abilityCardsPanel.revalidate();
            abilityCardsPanel.repaint();
            selectedCharacterId = null;
            abilityButton.setEnabled(false);
            return;
        }
        Player current = state.getTurnManager().getCurrentPlayer();
        if (current == null) {
            abilityCombo.setModel(new DefaultComboBoxModel<>(new String[0]));
            abilityCardsPanel.removeAll();
            abilityCardsPanel.revalidate();
            abilityCardsPanel.repaint();
            selectedCharacterId = null;
            abilityButton.setEnabled(false);
            return;
        }
        List<String> available = new ArrayList<>();
        for (Character character : current.getCharacters()) {
            if (character.isAvailable()) {
                available.add(character.getId());
            }
        }
        abilityCombo.setModel(new DefaultComboBoxModel<>(available.toArray(new String[0])));
        if (selectedCharacterId != null && !available.contains(selectedCharacterId)) {
            selectedCharacterId = null;
        }
        if (selectedCharacterId == null && !available.isEmpty()) {
            selectedCharacterId = available.get(0);
        }
        if (selectedCharacterId != null) {
            abilityCombo.setSelectedItem(selectedCharacterId);
        }
        abilityButton.setEnabled(!available.isEmpty());
        refreshAbilityCards(current);
    }

    private void refreshAbilityCards(Player player) {
        if (player == null) {
            abilityCardsPanel.removeAll();
            abilityCardsPanel.revalidate();
            abilityCardsPanel.repaint();
            return;
        }
        abilityCardsPanel.removeAll();
        for (Character character : player.getCharacters()) {
            boolean available = character.isAvailable();
            boolean selected = available && character.getId().equals(selectedCharacterId);
            ImageIcon icon = iconForCharacter(character);
            JLabel label = new JLabel(icon);
            label.setPreferredSize(new Dimension(ABILITY_CARD_WIDTH, ABILITY_CARD_HEIGHT));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            if (!available && icon != null) {
                label.setIcon(new ImageIcon(GrayFilter.createDisabledImage(icon.getImage())));
                label.setToolTipText("This card has already been used.");
            } else {
                label.setToolTipText(character.getDescription());
            }
            JPanel card = new JPanel(new BorderLayout());
            card.setOpaque(false);
            card.setBorder(createAbilityBorder(available, selected));
            if (available) {
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectedCharacterId = character.getId();
                        abilityCombo.setSelectedItem(selectedCharacterId);
                        refreshAbilityCards(player);
                    }
                });
            }
            card.add(label, BorderLayout.CENTER);
            JLabel nameLabel = new JLabel(character.getDisplayName(), SwingConstants.CENTER);
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));
            card.add(nameLabel, BorderLayout.SOUTH);
            abilityCardsPanel.add(card);
        }
        abilityCardsPanel.revalidate();
        abilityCardsPanel.repaint();
    }

    private void refreshCollectionPanel(Player player) {
        // Show the last 10 tiles collected
        if (player == null) {
            collectionPanel.removeAll();
            collectionPanel.revalidate();
            collectionPanel.repaint();
            return;
        }
        collectionPanel.removeAll();
        List<Tile> collected = player.getCollectedTiles();
        int start = Math.max(0, collected.size() - 10);
        for (int i = start; i < collected.size(); i++) {
            Tile tile = collected.get(i);
            ImageIcon icon = iconForTile(tile, COLLECTION_TILE_SIZE, COLLECTION_TILE_SIZE);
            JLabel label = icon != null ? new JLabel(icon) : new JLabel(tile.getCategory().name());
            label.setBorder(BorderFactory.createLineBorder(new Color(180, 150, 120)));
            collectionPanel.add(label);
        }
        collectionPanel.revalidate();
        collectionPanel.repaint();
    }

    @Override
    public RegionType promptRegionSelection(List<RegionSummary> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            return null;
        }
        Object[] options = summaries.stream()
                .map(summary -> summary.region().name() + " (" + summary.availableTiles() + "/" + summary.capacity() + ")")
                .toArray();
        int result = JOptionPane.showOptionDialog(frame,
            "Choose a region", "Regions",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        if (result >= 0 && result < summaries.size()) {
            return summaries.get(result).region();
        }
        return summaries.get(0).region();
    }

    @Override
    public void showMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override
    public void updateTimer(int secondsRemaining) {
        SwingUtilities.invokeLater(() -> {
            timerSecondsRemaining = Math.max(0, secondsRemaining);
            updateTimerLabel();
            if (timerSecondsRemaining == 0) {
                turnTimer.stop();
            } else if (!turnTimer.isRunning()) {
                turnTimer.start();
            }
        });
    }

    /**
     * Show final ranking when game is over.
     * Displays "Game Over" with winner announcement.
     */
    @Override
    public void showWinner(List<ScoreBreakdown> scores) {
        if (scores == null || scores.isEmpty()) {
            return;
        }
        audioManager.stop();
        
        // Build player ID to display name mapping
        Map<String, String> playerNames = new HashMap<>();
        if (latestState != null && latestState.getPlayers() != null) {
            for (Player player : latestState.getPlayers()) {
                playerNames.put(player.getId(), player.getDisplayName());
            }
        }
        
        // Include the thief in solo mode if present
        if (latestState != null && latestState.getPlayers().size() == 1) {
            // Check if THIEF is in the scores
            for (ScoreBreakdown score : scores) {
                if (score.getPlayerId().equals("THIEF")) {
                    playerNames.put("THIEF", "Thief");
                    break;
                }
            }
        }
        
        StringBuilder builder = new StringBuilder("Game Over\n\n");
        
        // Show the winner
        if (!scores.isEmpty()) {
            String winnerName = playerNames.getOrDefault(scores.get(0).getPlayerId(), scores.get(0).getPlayerId());
            builder.append(String.format("Winner: %s\n", winnerName));
        }
        
        builder.append("Final Ranking:\n\n");
        int rank = 1;
        for (ScoreBreakdown breakdown : scores) {
            String displayName = playerNames.getOrDefault(breakdown.getPlayerId(), breakdown.getPlayerId());
            builder.append(String.format("%d. %s: %d points\n", 
                    rank++,
                    displayName,
                    breakdown.getTotalPoints()));
            builder.append(String.format("   Mosaics: %d, Skeletons: %d, Amphorae: %d, Statues: %d\n\n",
                    breakdown.getMosaicPoints(),
                    breakdown.getSkeletonPoints(),
                    breakdown.getAmphoraPoints(),
                    breakdown.getStatuePoints()));
        }
        
        String text = builder.toString();
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(frame, text, "Game Over", JOptionPane.INFORMATION_MESSAGE));
    }

    @Override
    public void showError(String message, Throwable error) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(frame,
                message == null ? "Unknown error" : message,
                "Error",
                        JOptionPane.ERROR_MESSAGE));
    }

    private ImageIcon iconForCharacter(Character character) {
        String id = character.getId();
        int idx = id.indexOf('-');
        String key = idx >= 0 ? id.substring(idx + 1) : id;
        String file;
        switch (key) {
            case "ASSISTANT":
                file = "assistant.png";
                break;
            case "ARCHAEOLOGIST":
                file = "archaeologist.png";
                break;
            case "EXCAVATOR":
                file = "digger.png";
                break;
            case "PROFESSOR":
                file = "professor.png";
                break;
            case "PROGRAMMER":
                file = "coder.PNG";
                break;
            default:
                file = null;
        }
        return file == null ? null : getScaledIcon(file, ABILITY_CARD_WIDTH, ABILITY_CARD_HEIGHT);
    }

    private ImageIcon iconForTile(Tile tile, int width, int height) {
        if (tile == null) {
            return null;
        }
        String file = null;
        TileCategory category = tile.getCategory();
        switch (category) {
            case MOSAIKA:
                file = mosaicAsset(tile.getColor().orElse(TileColor.PRASINO));
                break;
            case AMFOREIS:
                file = amphoraAsset(tile.getColor().orElse(TileColor.MPLE));
                break;
            case AGALMATA:
                if (tile instanceof StatueTile) {
                    StatueTile statue = (StatueTile) tile;
                    file = statue.getStatueType() == StatueType.KARYATIDA ? "caryatid.png" : "sphinx.png";
                }
                break;
            case SKELETOS:
                if (tile instanceof SkeletonTile) {
                    SkeletonTile skeleton = (SkeletonTile) tile;
                    String size = skeleton.getSize() == SkeletonSize.MEGALOS ? "big" : "small";
                    String part = skeleton.isUpperPart() ? "top" : "bottom";
                    file = "skeleton_" + size + "_" + part + ".png";
                }
                break;
            case KATOLISTHISI:
                file = "landslide.png";
                break;
            default:
                break;
        }
        return file == null ? null : getScaledIcon(file, width, height);
    }

    private String mosaicAsset(TileColor color) {
        switch (color) {
            case KOKKINO:
                return "mosaic_red.png";
            case KITRINO:
                return "mosaic_yellow.png";
            case PRASINO:
            default:
                return "mosaic_green.png";
        }
    }

    private String amphoraAsset(TileColor color) {
        switch (color) {
            case KAFE:
                return "amphora_brown.png";
            case PRASINO:
                return "amphora_green.png";
            case MOV:
                return "amphora_purple.png";
            case KOKKINO:
                return "amphora_red.png";
            case KITRINO:
                return "amphora_yellow.png";
            case MPLE:
            default:
                return "amphora_blue.png";
        }
    }

    private ImageIcon getScaledIcon(String fileName, int width, int height) {
        String cacheKey = fileName + "-" + width + "x" + height;
        if (scaledIconCache.containsKey(cacheKey)) {
            return scaledIconCache.get(cacheKey);
        }
        ImageIcon base = loadIcon(fileName);
        if (base == null) {
            return null;
        }
        Image scaled = base.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        ImageIcon icon = new ImageIcon(scaled);
        scaledIconCache.put(cacheKey, icon);
        return icon;
    }

    private ImageIcon loadIcon(String fileName) {
        if (iconCache.containsKey(fileName)) {
            return iconCache.get(fileName);
        }
        Path path = Paths.get("src", "assets", "images", fileName);
        ImageIcon icon = Files.exists(path) ? new ImageIcon(path.toString()) : null;
        iconCache.put(fileName, icon);
        return icon;
    }

    private interface ControllerAction<T> {
        T execute() throws Exception;
    }

    private interface VoidControllerAction {
        void execute() throws Exception;
    }

    private interface AudioManager {
        void playForPlayer(String playerName);
        void stop();
        void shutdown();
        void setSoundEnabled(boolean enabled);
    }

    private static final class ClipAudioManager implements AudioManager {
        private Clip currentClip;
        private String currentKey;
        private boolean soundEnabled = true;

        @Override
        public synchronized void playForPlayer(String playerName) {
            if (!soundEnabled) {
                return;
            }
            String key = resolveKey(playerName);
            if (key == null) {
                stop();
                return;
            }
            if (key.equals(currentKey) && currentClip != null && currentClip.isRunning()) {
                return;
            }
            stop();
            Clip clip = loadClip(key);
            if (clip != null) {
                currentClip = clip;
                currentKey = key;
                currentClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }

        @Override
        public synchronized void setSoundEnabled(boolean enabled) {
            soundEnabled = enabled;
            if (!soundEnabled) {
                stop();
            }
        }

        private String resolveKey(String playerName) {
            if (playerName == null) {
                return null;
            }
            String digits = playerName.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
                digits = "1";
            }
            return "Player" + digits;
        }

        private Clip loadClip(String key) {
            Path path = Paths.get("src", "assets", "music", key + ".wav");
            if (!Files.exists(path)) {
                return null;
            }
            try (InputStream input = Files.newInputStream(path);
                 BufferedInputStream buffered = new BufferedInputStream(input);
                 AudioInputStream audioStream = AudioSystem.getAudioInputStream(buffered)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                return clip;
            } catch (Exception ex) {
                System.err.println("Failed to load music for " + key + ": " + ex.getMessage());
                return null;
            }
        }

        @Override
        public synchronized void stop() {
            if (currentClip != null) {
                currentClip.stop();
                currentClip.close();
                currentClip = null;
                currentKey = null;
            }
        }

        @Override
        public synchronized void shutdown() {
            stop();
        }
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

    private final class BoardCanvas extends JPanel {
        // Main board rendering with clickable regions
        private final Map<RegionType, RegionSlot> slots = new EnumMap<>(RegionType.class);
        private final Image background;
        private final Consumer<RegionType> clickHandler;

        BoardCanvas(Consumer<RegionType> clickHandler) {
            this.clickHandler = clickHandler;
            this.background = loadBackgroundImage();
            setMinimumSize(new Dimension(MIN_BOARD_WIDTH, MIN_BOARD_HEIGHT));
            setPreferredSize(new Dimension(MIN_BOARD_WIDTH, MIN_BOARD_HEIGHT));
            setLayout(null);
            initSlots();
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    updateSlotPositions();
                }
            });
        }

        private Image loadBackgroundImage() {
            ImageIcon icon = loadIcon("background.png");
            return icon != null ? icon.getImage() : null;
        }

        private void initSlots() {
            addSlot(RegionType.MOSAIKA);
            addSlot(RegionType.AGALMATA);
            addSlot(RegionType.AMFOREIS);
            addSlot(RegionType.SKELETOS);
            addSlot(RegionType.EISODOS);
            updateSlotPositions();
        }

        private void addSlot(RegionType type) {
            RegionSlot slot = new RegionSlot(type, clickHandler);
            slots.put(type, slot);
            add(slot);
        }

        private void updateSlotPositions() {
            int w = getWidth();
            int h = getHeight();
            
            // Compute positions as percentages of current board size
            setSlotPosition(RegionType.MOSAIKA, 0.09, 0.08, w, h);
            setSlotPosition(RegionType.AGALMATA, 0.64, 0.08, w, h);
            setSlotPosition(RegionType.AMFOREIS, 0.07, 0.56, w, h);
            setSlotPosition(RegionType.SKELETOS, 0.60, 0.58, w, h);
            setSlotPosition(RegionType.EISODOS, 0.34, 0.38, w, h);
        }

        private void setSlotPosition(RegionType type, double xRatio, double yRatio, int width, int height) {
            RegionSlot slot = slots.get(type);
            if (slot != null) {
                int x = (int) (xRatio * width);
                int y = (int) (yRatio * height);
                slot.setBounds(x, y, SLOT_SIZE, SLOT_SIZE);
            }
        }

        void updateRegion(RegionType type, int current, int capacity, ImageIcon preview) {
            RegionSlot slot = slots.get(type);
            if (slot != null) {
                slot.updateCounters(current, capacity);
                slot.setPreview(preview);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (background != null) {
                // Draw background scaled to fit panel
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.setColor(new Color(240, 230, 215));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    private static class RegionSlot extends JPanel {
        private final JLabel counter;
        private final JLabel preview;

        RegionSlot(RegionType regionType, Consumer<RegionType> clickHandler) {
            setLayout(null);
            setOpaque(false);
            setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));

            this.counter = new JLabel("0/0", SwingConstants.CENTER);
            counter.setFont(counter.getFont().deriveFont(Font.BOLD, 13f));
            counter.setForeground(new Color(70, 50, 30));
            counter.setBounds(0, SLOT_SIZE - 40, SLOT_SIZE, 28);

            this.preview = new JLabel();
            int previewOffset = (SLOT_SIZE - SLOT_PREVIEW_SIZE) / 2;
            preview.setBounds(previewOffset, 8, SLOT_PREVIEW_SIZE, SLOT_PREVIEW_SIZE);

            add(preview);
            add(counter);

            if (clickHandler != null && regionType != RegionType.EISODOS) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        clickHandler.accept(regionType);
                    }
                });
            }
        }

        void updateCounters(int current, int capacity) {
            counter.setText(current + "/" + capacity);
        }

        void setPreview(ImageIcon icon) {
            preview.setIcon(icon);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int shadowOffset = 6;
            int shadowWidth = getWidth() - shadowOffset;
            int shadowHeight = getHeight() - shadowOffset;
            g2.setColor(new Color(0, 0, 0, 35));
            g2.fillRoundRect(shadowOffset, shadowOffset, shadowWidth, shadowHeight, SLOT_ROUNDING, SLOT_ROUNDING);

            g2.setColor(new Color(243, 219, 184));
            g2.fillRoundRect(0, 0, shadowWidth, shadowHeight, SLOT_ROUNDING, SLOT_ROUNDING);
            g2.setColor(new Color(255, 247, 239, 230));
            int inset = 16;
            g2.fillRoundRect(inset, inset, shadowWidth - inset * 2, shadowHeight - inset * 2, SLOT_ROUNDING, SLOT_ROUNDING);
            g2.setColor(new Color(170, 134, 96));
            g2.drawRoundRect(0, 0, shadowWidth - 1, shadowHeight - 1, SLOT_ROUNDING, SLOT_ROUNDING);
            g2.dispose();
        }
    }
}