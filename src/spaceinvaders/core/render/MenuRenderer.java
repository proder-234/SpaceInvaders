package spaceinvaders.core.render;

import spaceinvaders.core.GameState;
import spaceinvaders.util.SpaceFont;

import java.awt.*;

/**
 * MenuRenderer — draws all non-gameplay screens and overlays:
 *   - Title screen (Classic / Clusters mode picker)
 *   - Difficulty selection screen (Clusters only)
 *   - How-to-Play / About screen (Clusters only)
 *   - Pause overlay
 *   - Game-over overlay
 *
 * All button regions are registered with the caller-supplied PaintingActions
 * so SpaceInvadersUI can dispatch mouse clicks correctly.
 */
public class MenuRenderer {

    private final PaintingActions parent;

    // ── Button palette ────────────────────────────────────────────────────────
    private static final Color ICON_IRON_COMET     = new Color(95, 130, 100);
    private static final Color ICON_SCOUT_INVADER  = new Color(220, 40, 40);
    private static final Color ICON_DEFAULT_YELLOW = new Color(230, 180, 30);

    static final Color BTN_CLASSIC  = ICON_DEFAULT_YELLOW;
    static final Color BTN_CLUSTERS = ICON_SCOUT_INVADER;
    static final Color BTN_RESTART  = new Color(80, 220, 80);
    static final Color BTN_QUIT     = new Color(255, 70, 70);
    static final Color BTN_RESUME   = new Color(60, 180, 255);
    static final Color BTN_BACK     = ICON_DEFAULT_YELLOW;

    static final Color INVADER_ELITE_COLOR   = ICON_SCOUT_INVADER;
    static final Color INVADER_SOLDIER_COLOR = ICON_IRON_COMET;
    static final Color INVADER_GRUNT_COLOR   = ICON_DEFAULT_YELLOW;

    private static final int TITLE_ICON_SIDE_SIZE   = 50;
    private static final int TITLE_ICON_CENTER_SIZE = 84;
    private static final int TITLE_ICON_GAP         = 24;
    private static final int TITLE_ICON_PADDING     = 12;

    // ── Font helpers ──────────────────────────────────────────────────────────

    static Font uiFont(int size, boolean bold) {
        return SpaceFont.uiFont(bold ? Font.BOLD : Font.PLAIN, size);
    }

    static Font displayFont(int size) {
        return SpaceFont.uiFont(Font.BOLD, size);
    }

    public MenuRenderer(PaintingActions parent) {
        this.parent = parent;
    }

    // ── Game Over ─────────────────────────────────────────────────────────────

    public void drawGameOver(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, state.getPanelWidth(), state.getPanelHeight());

        int cx = state.getPanelWidth() / 2;
        int cy = state.getPanelHeight() / 2;

        g2.setColor(Color.RED);
        g2.setFont(uiFont(48, true));
        String title = "GAME OVER";
        g2.drawString(title, cx - g2.getFontMetrics().stringWidth(title) / 2, cy - 80);

        g2.setColor(Color.WHITE);
        g2.setFont(uiFont(24, false));
        String scoreText = "Final Score: " + state.getScore();
        g2.drawString(scoreText, cx - g2.getFontMetrics().stringWidth(scoreText) / 2, cy - 35);

        boolean isNewHigh = state.getScore() > 0 && state.getScore() >= state.getHighScore();
        if (isNewHigh) {
            g2.setColor(new Color(255, 215, 0));
            g2.setFont(uiFont(20, true));
            String newHi = "NEW HIGH SCORE!";
            g2.drawString(newHi, cx - g2.getFontMetrics().stringWidth(newHi) / 2, cy);
        } else {
            g2.setColor(new Color(255, 215, 0));
            g2.setFont(uiFont(18, false));
            String hiText = "High Score: " + state.getHighScore();
            g2.drawString(hiText, cx - g2.getFontMetrics().stringWidth(hiText) / 2, cy);
        }

        int btnY = cy + 25;
        parent.drawButton(g2, "restart", "RESTART", "R / r", cx, btnY, BTN_RESTART);
        parent.drawButton(g2, "quit", "QUIT TO MENU", "Q / q / Esc", cx, btnY + 58, BTN_QUIT);
    }

    // ── Pause overlay ─────────────────────────────────────────────────────────

    public void drawPauseOverlay(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, state.getPanelWidth(), state.getPanelHeight());

        int cx = state.getPanelWidth() / 2;
        int cy = state.getPanelHeight() / 2;

        g2.setColor(Color.CYAN);
        g2.setFont(uiFont(48, true));
        String title = "PAUSED";
        g2.drawString(title, cx - g2.getFontMetrics().stringWidth(title) / 2, cy - 70);

        int btnY = cy - 15;
        parent.drawButton(g2, "resume",  "RESUME",       "Esc / P / p", cx, btnY,      BTN_RESUME);
        parent.drawButton(g2, "restart", "RESTART",      "R / r",       cx, btnY + 58, BTN_RESTART);
        parent.drawButton(g2, "quit",    "QUIT TO MENU", "Q / q",       cx, btnY + 116, BTN_QUIT);
    }

    // ── Title screen ──────────────────────────────────────────────────────────

    public void drawTitleScreen(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, state.getPanelWidth(), state.getPanelHeight());
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = state.getPanelWidth() / 2;
        int h  = state.getPanelHeight();

        g2.setFont(displayFont(52));
        drawCenteredOutlined(g2, "SPACE",    cx, h / 4,      INVADER_SOLDIER_COLOR, new Color(255, 255, 255, 220));
        drawCenteredOutlined(g2, "INVADERS", cx, h / 4 + 60, INVADER_SOLDIER_COLOR, new Color(255, 255, 255, 220));

        int titleBottom = (h / 4 + 60) + g2.getFontMetrics(displayFont(52)).getDescent();
        int promptTop   = (h / 2 + 38) - g2.getFontMetrics(uiFont(20, true)).getAscent();
        drawTitleInvadersBetween(g2, cx, titleBottom, promptTop);

        g2.setFont(uiFont(20, true));
        drawCenteredOutlined(g2, "SELECT A MODE OPTION", cx, h / 2 + 38,
                INVADER_SOLDIER_COLOR, new Color(15, 20, 35, 230));

        parent.drawButton(g2, "mode_classic",  "CLASSIC",  null, cx, h / 2 + 60,  BTN_CLASSIC);
        parent.drawButton(g2, "mode_clusters", "CLUSTERS", null, cx, h / 2 + 115, BTN_CLUSTERS);
    }

    // ── Difficulty screen ─────────────────────────────────────────────────────

    public void drawDifficultyScreen(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, state.getPanelWidth(), state.getPanelHeight());
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = state.getPanelWidth() / 2;
        int h  = state.getPanelHeight();

        g2.setFont(displayFont(46));
        drawCenteredOutlined(g2, "SELECT",     cx, h / 4,      INVADER_SOLDIER_COLOR, new Color(255, 255, 255, 220));
        drawCenteredOutlined(g2, "DIFFICULTY", cx, h / 4 + 56, INVADER_SOLDIER_COLOR, new Color(255, 255, 255, 220));

        int titleBottom = (h / 4 + 56) + g2.getFontMetrics(displayFont(46)).getDescent();
        int optionsBaseY = h / 2 + 40;
        int selectorTop = optionsBaseY - g2.getFontMetrics(uiFont(24, true)).getAscent() - 20;
        drawTitleInvadersBetween(g2, cx, titleBottom, selectorTop);

        drawDifficultySelector(g2, cx, optionsBaseY, state);

        parent.drawButton(g2, "diff_start",     "START",          null, cx, optionsBaseY + 60,  INVADER_GRUNT_COLOR);
        parent.drawButton(g2, "diff_howtoplay", "HOW TO PLAY",    null, cx, optionsBaseY + 115, INVADER_SOLDIER_COLOR);
        parent.drawButton(g2, "diff_back",      "BACK TO TITLE",  null, cx, optionsBaseY + 170, INVADER_ELITE_COLOR);
    }

    // ── About / How-to-Play screen ────────────────────────────────────────────

    public void drawAboutScreen(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W = state.getPanelWidth(), H = state.getPanelHeight(), cx = W / 2;

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, W, H);

        // Starfield
        java.util.Random rng = new java.util.Random(42L);
        g2.setColor(new Color(255, 255, 255, 60));
        for (int i = 0; i < 80; i++) {
            int ss = rng.nextInt(2) + 1;
            g2.fillOval(rng.nextInt(W), rng.nextInt(H), ss, ss);
        }

        // Header bar
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, W, 52);
        g2.setFont(displayFont(26));
        g2.setColor(new Color(90, 255, 90));
        String headerTitle = "HOW TO PLAY  —  CLUSTERS MODE";
        g2.drawString(headerTitle, cx - g2.getFontMetrics().stringWidth(headerTitle) / 2, 36);
        g2.setColor(new Color(90, 255, 90, 80));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(20, 50, W - 20, 50);

        int colW = (W - 60) / 2;
        int leftX = 20, rightX = leftX + colW + 20;
        int y = 70;

        // Left column
        y = drawSectionHeader(g2, "OBJECTIVE",   leftX, y, new Color(0, 220, 255));
        y = drawBodyLine(g2, "Destroy all alien invaders before",       leftX, y);
        y = drawBodyLine(g2, "they reach the bottom of the screen.",    leftX, y);
        y = drawBodyLine(g2, "Survive as many waves as possible!",      leftX, y);
        y += 10;
        y = drawSectionHeader(g2, "CONTROLS",    leftX, y, new Color(0, 220, 255));
        y = drawShortcutLine(g2, "LEFT / RIGHT", "Move shooter",        leftX, y);
        y = drawShortcutLine(g2, "Space",        "Fire (hold = rapid)", leftX, y);
        y = drawShortcutLine(g2, "P / Esc",      "Pause / Resume",      leftX, y);
        y = drawShortcutLine(g2, "||",           "Pause (top-right)",   leftX, y);
        y = drawShortcutLine(g2, "R",            "Restart (on pause)",  leftX, y);
        y = drawShortcutLine(g2, "Q",            "Quit to title",       leftX, y);
        y += 10;
        y = drawSectionHeader(g2, "WAVE SYSTEM", leftX, y, new Color(0, 220, 255));
        y = drawBodyLine(g2, "Invaders march in grid formation.",        leftX, y);
        y = drawBodyLine(g2, "Clear all of them → next wave spawns.",    leftX, y);
        y = drawBodyLine(g2, "Each wave is faster and more aggressive.", leftX, y);
        y = drawBodyLine(g2, "Watch the WAVE counter at the top.",       leftX, y);
        y += 10;
        y = drawSectionHeader(g2, "SHIELDS",     leftX, y, new Color(0, 220, 255));
        y = drawBodyLine(g2, "Green barriers protect you from",          leftX, y);
        y = drawBodyLine(g2, "enemy bullets. They degrade on hit —",     leftX, y);
        y = drawBodyLine(g2, "colour shifts red as health drops.",       leftX, y);
        y = drawBodyLine(g2, "Grab Shield Repair power-ups to restore.", leftX, y);

        // Right column
        int ry = 70;
        ry = drawSectionHeader(g2, "INVADER TYPES", rightX, ry, new Color(255, 180, 0));
        FontMetrics shortFm = g2.getFontMetrics(uiFont(11, true));
        int spriteSize = shortFm.getAscent();

        GameRenderer gr = new GameRenderer();
        g2.setColor(Color.MAGENTA);
        gr.drawEliteSprite(g2, rightX, ry + shortFm.getAscent() - spriteSize, spriteSize);
        ry = drawShortcutLine(g2, "Elite",   "30 pts — toughest, rare",     rightX + spriteSize + 4, ry);
        g2.setColor(new Color(0, 180, 0));
        gr.drawGruntSprite(g2, rightX, ry + shortFm.getAscent() - spriteSize, spriteSize);
        ry = drawShortcutLine(g2, "Grunt",   "10 pts — most common",        rightX + spriteSize + 4, ry);
        g2.setColor(ICON_DEFAULT_YELLOW);
        gr.drawSoldierSprite(g2, rightX, ry + shortFm.getAscent() - spriteSize, spriteSize);
        ry = drawShortcutLine(g2, "Sprite",  "20-50 pts — heavy variants",  rightX + spriteSize + 4, ry);
        ry += 10;

        ry = drawSectionHeader(g2, "POWER-UPS", rightX, ry, new Color(255, 180, 0));
        ry = drawBodyLine(g2, "Destroyed invaders sometimes drop",     rightX, ry);
        ry = drawBodyLine(g2, "glowing orbs — catch them fast!",       rightX, ry);
        ry += 4;
        ry = drawPowerUpLine(g2, "⚡", new Color(0, 220, 255),  "Rapid Fire",    "Faster shooting for 5s", rightX, ry);
        ry = drawPowerUpLine(g2, "♥",  new Color(255, 80, 80),  "Extra Life",    "+1 life",                rightX, ry);
        ry = drawPowerUpLine(g2, "🛡", new Color(80, 220, 80),  "Shield Repair", "Restores all shields",   rightX, ry);
        ry += 10;

        ry = drawSectionHeader(g2, "DIFFICULTY", rightX, ry, new Color(255, 180, 0));
        ry = drawDiffLine(g2, "EASY",   new Color(80, 220, 80),  "Slower invaders, less fire",  rightX, ry);
        ry = drawDiffLine(g2, "NORMAL", new Color(80, 180, 255), "Balanced — recommended",      rightX, ry);
        ry = drawDiffLine(g2, "HARD",   new Color(255, 80, 80),  "Fast, frequent enemy fire",   rightX, ry);
        ry += 10;

        ry = drawSectionHeader(g2, "TIPS", rightX, ry, new Color(255, 180, 0));
        ry = drawBodyLine(g2, "• Stay behind shields when possible.",       rightX, ry);
        ry = drawBodyLine(g2, "• Rapid Fire shreds dense formations.",      rightX, ry);
        ry = drawBodyLine(g2, "• Invaders at bottom = instant life lost.",  rightX, ry);
        ry = drawBodyLine(g2, "• High score is saved between sessions.",    rightX, ry);

        // Bottom bar
        int btnY = H - 60;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, btnY - 12, W, H - (btnY - 12));
        g2.setColor(new Color(90, 255, 90, 60));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(20, btnY - 12, W - 20, btnY - 12);
        parent.drawButton(g2, "about_back", "BACK TO DIFFICULTY", null, cx, btnY - 4, BTN_BACK);
    }

    // ── Private drawing helpers ───────────────────────────────────────────────

    private int drawSectionHeader(Graphics2D g2, String text, int x, int y, Color color) {
        g2.setFont(uiFont(13, true));
        g2.setColor(color);
        g2.drawString(text, x, y + g2.getFontMetrics().getAscent());
        int lineY = y + g2.getFontMetrics().getAscent() + 3;
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(x, lineY, x + 200, lineY);
        return lineY + 10;
    }

    private int drawBodyLine(Graphics2D g2, String text, int x, int y) {
        g2.setFont(uiFont(11, false));
        g2.setColor(new Color(210, 210, 210));
        g2.drawString(text, x, y + g2.getFontMetrics().getAscent());
        return y + g2.getFontMetrics().getHeight();
    }

    private int drawShortcutLine(Graphics2D g2, String key, String desc, int x, int y) {
        FontMetrics fm = g2.getFontMetrics(uiFont(11, true));
        g2.setFont(uiFont(11, true));
        g2.setColor(new Color(255, 220, 80));
        g2.drawString(key, x, y + fm.getAscent());
        g2.setFont(uiFont(11, false));
        g2.setColor(new Color(210, 210, 210));
        g2.drawString("  " + desc, x + fm.stringWidth(key), y + fm.getAscent());
        return y + fm.getHeight() + 1;
    }

    private int drawPowerUpLine(Graphics2D g2, String symbol, Color symColor,
                                String label, String desc, int x, int y) {
        g2.setFont(new Font("Dialog", Font.BOLD, 13));
        g2.setColor(symColor);
        g2.drawString(symbol, x, y + 14);
        g2.setFont(uiFont(11, true));
        g2.setColor(symColor);
        g2.drawString(label, x + 22, y + 13);
        g2.setFont(uiFont(10, false));
        g2.setColor(new Color(180, 180, 180));
        g2.drawString("— " + desc,
                x + 22 + g2.getFontMetrics(uiFont(11, true)).stringWidth(label) + 4, y + 13);
        return y + 20;
    }

    private int drawDiffLine(Graphics2D g2, String level, Color col, String desc, int x, int y) {
        g2.setFont(uiFont(11, true));
        g2.setColor(col);
        g2.drawString(level, x, y + g2.getFontMetrics().getAscent());
        int kw = g2.getFontMetrics().stringWidth(level);
        g2.setFont(uiFont(11, false));
        g2.setColor(new Color(200, 200, 200));
        g2.drawString("  — " + desc, x + kw, y + g2.getFontMetrics().getAscent());
        return y + g2.getFontMetrics().getHeight() + 2;
    }

    private void drawCenteredOutlined(Graphics2D g2, String text, int cx, int baselineY,
                                       Color fill, Color outline) {
        FontMetrics fm = g2.getFontMetrics();
        int x = cx - fm.stringWidth(text) / 2;
        g2.setColor(new Color(255, 255, 255, 110));
        g2.drawString(text, x + 2, baselineY + 2);
        g2.setColor(outline);
        g2.drawString(text, x - 1, baselineY);
        g2.drawString(text, x + 1, baselineY);
        g2.drawString(text, x, baselineY - 1);
        g2.drawString(text, x, baselineY + 1);
        g2.setColor(fill);
        g2.drawString(text, x, baselineY);
    }

    /** Lazily loaded Phantom Vortex image (Shooter3.jpg) for the title screen centre slot. */
    private java.awt.image.BufferedImage phantomVortexImage;
    private boolean phantomVortexLoaded = false;

    private java.awt.Image getPhantomVortexImage() {
        if (!phantomVortexLoaded) {
            phantomVortexLoaded = true;
            try {
                java.net.URL url = getClass().getResource(
                        "/spaceinvaders/resources/Images/Shooter3.jpg");
                if (url != null) {
                    phantomVortexImage = javax.imageio.ImageIO.read(url);
                }
            } catch (java.io.IOException ignored) {
                // Falls back to vector sprite below
            }
        }
        return phantomVortexImage;
    }

    private void drawTitleInvaders(Graphics2D g2, int cx, int baseY) {
        int sideSize   = TITLE_ICON_SIDE_SIZE;
        int centerSize = TITLE_ICON_CENTER_SIZE;
        int gap = TITLE_ICON_GAP;
        int totalW = sideSize + centerSize + sideSize + gap * 2;
        int startX = cx - totalW / 2;

        int sideY   = baseY + (centerSize - sideSize) / 2;
        int leftX   = startX;
        int midX    = leftX + sideSize + gap;
        int rightX  = midX + centerSize + gap;

        GameRenderer gr = new GameRenderer();

        // Left — Scout invader sprite
        g2.setColor(ICON_SCOUT_INVADER);
        gr.drawScoutSprite(g2, leftX, sideY, sideSize);

        // Centre — Phantom Vortex (Shooter3.jpg); falls back to vector if missing
        java.awt.Image pvImg = getPhantomVortexImage();
        if (pvImg != null) {
            g2.drawImage(pvImg, midX, baseY, centerSize, centerSize, null);
        } else {
            g2.setColor(ICON_IRON_COMET);
            gr.drawSoldierSprite(g2, midX, baseY, centerSize);
        }

        // Right — Soldier sprite
        g2.setColor(ICON_DEFAULT_YELLOW);
        gr.drawSoldierSprite(g2, rightX, sideY, sideSize);
    }

    private void drawTitleInvadersBetween(Graphics2D g2, int cx, int top, int bottom) {
        int t   = top + TITLE_ICON_PADDING;
        int b   = bottom - TITLE_ICON_PADDING;
        int avH = b - t;
        int baseY = t;
        if (avH > TITLE_ICON_CENTER_SIZE) baseY = t + (avH - TITLE_ICON_CENTER_SIZE) / 2;
        drawTitleInvaders(g2, cx, baseY);
    }

    private void drawDifficultySelector(Graphics2D g2, int cx, int y, GameState state) {
        GameState.Difficulty current = state.getDifficulty();
        GameState.Difficulty[] all   = GameState.Difficulty.values();

        g2.setFont(uiFont(24, true));
        FontMetrics fm = g2.getFontMetrics();

        int totalWidth = 0;
        int spacing = 42;
        int[] widths = new int[all.length];
        for (int i = 0; i < all.length; i++) {
            widths[i] = fm.stringWidth(all[i].getLabel());
            totalWidth += widths[i];
        }
        totalWidth += spacing * (all.length - 1);

        int drawX = cx - totalWidth / 2;

        g2.setFont(uiFont(30, true));
        FontMetrics arrowFm = g2.getFontMetrics();
        String leftArrow = "<", rightArrow = ">";
        int arrowPad = 20;
        int arrowW   = arrowFm.stringWidth(leftArrow);
        int leftArrowX  = drawX - arrowPad - arrowW;
        int rightArrowX = drawX + totalWidth + arrowPad;

        Rectangle leftBounds  = new Rectangle(leftArrowX - 8, y - arrowFm.getAscent() - 4, arrowW + 16, arrowFm.getHeight() + 8);
        Rectangle rightBounds = new Rectangle(rightArrowX - 8, y - arrowFm.getAscent() - 4, arrowW + 16, arrowFm.getHeight() + 8);
        parent.getActiveButtons().put("diff_left", leftBounds);
        parent.getActiveButtons().put("diff_right", rightBounds);

        Point mouse = parent.getMousePosition();
        g2.setColor(mouse != null && leftBounds.contains(mouse)  ? Color.WHITE : new Color(150, 220, 255));
        g2.drawString(leftArrow, leftArrowX, y);
        g2.setColor(mouse != null && rightBounds.contains(mouse) ? Color.WHITE : new Color(150, 220, 255));
        g2.drawString(rightArrow, rightArrowX, y);

        g2.setFont(uiFont(24, true));
        for (int i = 0; i < all.length; i++) {
            boolean selected = all[i] == current;
            if (selected) {
                Color highlight;
                switch (all[i]) {
                    case EASY: highlight = new Color(80, 220, 80); break;
                    case HARD: highlight = new Color(255, 80, 80); break;
                    default:   highlight = new Color(80, 180, 255); break;
                }
                g2.setColor(highlight);
                int boxPad = 6;
                g2.drawRoundRect(drawX - boxPad, y - fm.getAscent() - 2,
                        widths[i] + boxPad * 2, fm.getHeight() + 4, 8, 8);
                g2.drawString(all[i].getLabel(), drawX, y);
            } else {
                g2.setColor(new Color(170, 190, 210));
                g2.drawString(all[i].getLabel(), drawX, y);
            }
            drawX += widths[i] + spacing;
        }
    }
}
