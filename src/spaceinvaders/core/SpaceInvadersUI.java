package spaceinvaders.core;

import spaceinvaders.core.render.*;
import spaceinvaders.util.GameExceptions;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.Random;

/**
 * SpaceInvadersUI — AWT-EventQueue-0 responsibility: RENDERING ONLY.
 *
 * Rendering is fully delegated to the four render classes:
 *   - GameRenderer      (world entities)
 *   - EffectsRenderer   (explosions, wave banner)
 *   - UIRenderer        (HUD, indicators, pause icon)
 *   - MenuRenderer      (all screen / overlay drawing)
 *
 * Screen routing handles: TITLE, DIFFICULTY, ABOUT, PLAYING (with PAUSED
 * and GAME OVER overlays). All screens added in the updated zip are present.
 */
public class SpaceInvadersUI extends JPanel implements KeyListener {

    private static final int REPAINT_INTERVAL_MS = 20; // 50 Hz

    private final Timer           repaintTimer;
    private final Random          shakeRng = new Random();
    private final GameState       gameState;
    private final ListenerActions listenerActions;
    private final PaintingActions paintingActions;
    private final GameRenderer    gameRenderer;
    private final EffectsRenderer effectsRenderer;
    private final UIRenderer      uiRenderer;
    private final MenuRenderer    menuRenderer;
    private       GameCalculator  gameCalculator;

    public SpaceInvadersUI() {
        gameState        = new GameState();
        listenerActions  = new ListenerActions();
        paintingActions  = new PaintingActions();
        gameRenderer     = paintingActions.game();
        effectsRenderer  = paintingActions.effects();
        uiRenderer       = paintingActions.ui();
        menuRenderer     = paintingActions.menu();

        loadDefaultImages();

        setFocusable(true);
        setBackground(Color.BLACK);
        addKeyListener(this);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleMouseClick(e.getX(), e.getY()); }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                paintingActions.setMousePosition(e.getPoint());
                updateCursor(e.getX(), e.getY());
            }
        });

        repaintTimer = new Timer(REPAINT_INTERVAL_MS, e -> repaint());

        gameCalculator = new GameCalculator(gameState);
        gameCalculator.start();
        repaintTimer.start();

        gameState.getSoundManager().startBackgroundMusic();
    }

    public GameState getGameState() { return gameState; }

    // ── KeyListener ───────────────────────────────────────────────────────────
    @Override public void keyPressed(KeyEvent e)  { listenerActions.keyPressed(e,  gameState); }
    @Override public void keyReleased(KeyEvent e) { listenerActions.keyReleased(e, gameState); }
    @Override public void keyTyped(KeyEvent e)    {}

    // ── Rendering ─────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        final int w = getWidth(), h = getHeight();
        SwingUtilities.invokeLater(() -> {
            gameState.setPanelWidth(w);
            gameState.setPanelHeight(h);
        });

        paintingActions.clearActiveButtons();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);

        // Title screen
        if (gameState.isInTitleScreen()) {
            gameState.setPanelWidth(w); gameState.setPanelHeight(h);
            menuRenderer.drawTitleScreen(g, gameState);
            return;
        }

        // Difficulty screen (Clusters only)
        if (gameState.isInDifficultyScreen()) {
            gameState.setPanelWidth(w); gameState.setPanelHeight(h);
            menuRenderer.drawDifficultyScreen(g, gameState);
            return;
        }

        // About / How-to-Play screen (Clusters only)
        if (gameState.isInAboutScreen()) {
            gameState.setPanelWidth(w); gameState.setPanelHeight(h);
            menuRenderer.drawAboutScreen(g, gameState);
            return;
        }

        // Game screen
        gameState.setPanelWidth(w); gameState.setPanelHeight(h);
        Graphics2D g2 = (Graphics2D) g;

        boolean shake = gameState.isScreenShakeEnabled() && gameState.isScreenShaking();
        Runnable worldRender = () -> {
            gameRenderer.drawShooter(g, gameState, this);
            gameRenderer.drawInvaders(g, gameState, this);
            gameRenderer.drawShields(g, gameState);
            gameRenderer.drawBullets(g, gameState);
            gameRenderer.drawEnemyBullets(g, gameState);
            effectsRenderer.drawExplosions(g, gameState);
            gameRenderer.drawPowerUps(g, gameState);
        };

        if (shake) {
            int shakeX = shakeRng.nextInt(9) - 4;
            int shakeY = shakeRng.nextInt(9) - 4;
            g2.translate(shakeX, shakeY);
            worldRender.run();
            g2.translate(-shakeX, -shakeY);
        } else {
            worldRender.run();
        }

        // HUD — mode-aware
        uiRenderer.drawHUD(g, gameState, paintingActions.getActiveButtons());
        if (gameState.getMode() == GameState.GameMode.CLUSTERS) {
            uiRenderer.drawDifficultyIndicator(g, gameState);
            effectsRenderer.drawWaveAnnouncement(g, gameState);
        }
        uiRenderer.drawActivePowerUpIndicator(g, gameState);

        // Top-right pause icon during active play
        if (!gameState.isPaused() && gameState.isAlive()) {
            uiRenderer.drawQuitIcon(g, gameState, paintingActions.getActiveButtons());
        }

        // Overlays
        if (gameState.isPaused()) {
            menuRenderer.drawPauseOverlay(g, gameState);
        } else if (!gameState.isAlive()) {
            menuRenderer.drawGameOver(g, gameState);
        }
    }

    // ── Mouse handling ────────────────────────────────────────────────────────
    private void handleMouseClick(int x, int y) {
        String button = paintingActions.getClickedButton(x, y);
        if (button == null) return;
        switch (button) {
            case "mode_classic"   -> { if (gameState.isInTitleScreen()) { gameState.setMode(GameState.GameMode.CLASSIC); gameState.startGame(); } }
            case "mode_clusters"  -> { if (gameState.isInTitleScreen()) { gameState.setMode(GameState.GameMode.CLUSTERS); gameState.gotoDifficultyScreen(); } }
            case "diff_left"      -> { if (gameState.isInDifficultyScreen()) gameState.cycleDifficultyDown(); }
            case "diff_right"     -> { if (gameState.isInDifficultyScreen()) gameState.cycleDifficultyUp(); }
            case "diff_start"     -> { if (gameState.isInDifficultyScreen()) gameState.startGame(); }
            case "diff_back"      -> { if (gameState.isInDifficultyScreen()) gameState.reset(); }
            case "diff_howtoplay" -> { if (gameState.isInDifficultyScreen()) gameState.gotoAboutScreen(); }
            case "about_back"     -> { if (gameState.isInAboutScreen()) gameState.gotoDifficultyScreen(); }
            case "resume"         -> { if (gameState.isPaused()) gameState.togglePause(); }
            case "restart"        -> gameState.restartGame();
            case "quit"           -> gameState.reset();
            case "pause_icon"     -> { if (gameState.isPlaying() && gameState.isAlive() && !gameState.isPaused()) gameState.togglePause(); }
        }
        requestFocusInWindow();
    }

    private void updateCursor(int x, int y) {
        setCursor(paintingActions.isOverAnyButton(x, y)
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
    }

    // ── Image loading ─────────────────────────────────────────────────────────
    private void loadDefaultImages() {
        try {
            boolean clusters = gameState.getMode() == GameState.GameMode.CLUSTERS;
            String shooterPath = clusters
                    ? "/spaceinvaders/resources/Images/Shooter3.jpg"
                    : "/spaceinvaders/resources/Images/ShooterImage.png";
            gameState.setShooterImage(ImageIO.read(getClass().getResource(shooterPath)));
            gameState.setInvaderImage(ImageIO.read(getClass().getResource("/spaceinvaders/resources/Images/InvaderImage.png")));
            gameState.setUseInvaderImage(!clusters);
        } catch (IOException e) {
            GameExceptions.handleDefaultImageLoadFailure("shooter/invader", e);
        }
    }

    // ── Shutdown ──────────────────────────────────────────────────────────────
    public void shutdown() {
        if (gameCalculator != null) gameCalculator.stopThread();
        if (repaintTimer   != null) repaintTimer.stop();
        gameState.getSoundManager().shutdown();
    }
}
