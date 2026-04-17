package spaceinvaders.core.render;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * PaintingActions — button registry and shared drawing utilities for all renderers.
 *
 * Responsibilities (SRP):
 *  - Tracks active clickable button regions (used by SpaceInvadersUI for hit-testing).
 *  - Tracks current mouse position for hover effects.
 *  - Exposes the shared {@link #drawButton} helper used by MenuRenderer.
 *  - Provides accessor refs to the four specialized renderers.
 *
 * All actual drawing is delegated to:
 *  - {@link GameRenderer}     — shooter, invaders, bullets, shields, power-ups
 *  - {@link EffectsRenderer}  — explosions, screen shake, wave announcements
 *  - {@link UIRenderer}       — HUD, difficulty indicator, power-up indicators
 *  - {@link MenuRenderer}     — title, difficulty, about, pause, game-over screens
 */
public class PaintingActions {

    private final Map<String, Rectangle> activeButtons = new HashMap<>();
    private Point mousePosition = null;

    private final GameRenderer    gameRenderer    = new GameRenderer();
    private final EffectsRenderer effectsRenderer = new EffectsRenderer();
    private final UIRenderer      uiRenderer      = new UIRenderer();
    private final MenuRenderer    menuRenderer    = new MenuRenderer(this);

    // ── Button management ─────────────────────────────────────────────────────

    public void clearActiveButtons()          { activeButtons.clear(); }
    public void setMousePosition(Point p)     { this.mousePosition = p; }

    public String getClickedButton(int x, int y) {
        for (Map.Entry<String, Rectangle> entry : activeButtons.entrySet()) {
            if (entry.getValue().contains(x, y)) return entry.getKey();
        }
        return null;
    }

    public boolean isOverAnyButton(int x, int y) {
        for (Rectangle r : activeButtons.values()) {
            if (r.contains(x, y)) return true;
        }
        return false;
    }

    public Map<String, Rectangle> getActiveButtons() { return activeButtons; }
    Point                  getMousePosition()  { return mousePosition; }

    // ── Renderer accessors ────────────────────────────────────────────────────

    public GameRenderer    game()    { return gameRenderer; }
    public EffectsRenderer effects() { return effectsRenderer; }
    public UIRenderer      ui()      { return uiRenderer; }
    public MenuRenderer    menu()    { return menuRenderer; }

    // ── Shared button drawing utility (used by MenuRenderer) ──────────────────

    void drawButton(Graphics2D g2, String id, String label, String shortcut,
                    int cx, int y, Color baseColor) {
        int width = 220, height = 42;
        Rectangle bounds = new Rectangle(cx - width / 2, y, width, height);
        activeButtons.put(id, bounds);

        boolean hovered = mousePosition != null && bounds.contains(mousePosition);

        // Outer glow
        int glowAlpha = hovered ? 140 : 60;
        g2.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), glowAlpha));
        g2.setStroke(new BasicStroke(6f));
        g2.drawRoundRect(bounds.x - 2, bounds.y - 2, bounds.width + 4, bounds.height + 4, 14, 14);

        // Gradient fill
        Color topC = hovered ? baseColor.brighter() : baseColor;
        Color botC = new Color(
                Math.max(0, topC.getRed()   - 60),
                Math.max(0, topC.getGreen() - 60),
                Math.max(0, topC.getBlue()  - 60),
                235);
        g2.setPaint(new GradientPaint(0, bounds.y, topC, 0, bounds.y + bounds.height, botC));
        g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

        // Outline
        g2.setPaint(null);
        g2.setColor(hovered ? new Color(255, 255, 255, 240) : new Color(255, 255, 255, 110));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

        // Label
        g2.setColor(Color.WHITE);
        g2.setFont(MenuRenderer.uiFont(16, true));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, cx - fm.stringWidth(label) / 2,
                y + height / 2 + fm.getAscent() / 2 - 2);

        // Optional shortcut hint
        if (shortcut != null) {
            g2.setColor(new Color(190, 190, 190));
            g2.setFont(MenuRenderer.uiFont(11, false));
            fm = g2.getFontMetrics();
            g2.drawString(shortcut, cx - fm.stringWidth(shortcut) / 2, y + height + 14);
        }
    }
}
