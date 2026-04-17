package spaceinvaders.core.render;

import spaceinvaders.core.GameState;

import java.awt.*;

/**
 * UIRenderer — draws the HUD overlay, difficulty indicator, power-up indicators,
 * and the top-right pause icon. Mode-aware: Classic mode hides lives/wave/HI.
 */
public class UIRenderer {

    private static final int QUIT_ICON_DIAMETER = 22;
    private static final int QUIT_ICON_PAD = 8;

    // ── HUD ───────────────────────────────────────────────────────────────────

    public void drawHUD(Graphics g, GameState state, java.util.Map<String, Rectangle> activeButtons) {
        boolean clusters = state.getMode() == GameState.GameMode.CLUSTERS;

        g.setColor(Color.WHITE);
        g.setFont(MenuRenderer.uiFont(20, true));
        g.drawString("Score: " + state.getScore(), 10, 25);

        if (clusters) {
            String livesText = "Lives: " + state.getLives();
            int lw = g.getFontMetrics().stringWidth(livesText);
            g.drawString(livesText,
                    state.getPanelWidth() - lw - (QUIT_ICON_DIAMETER + QUIT_ICON_PAD + 10), 25);

            if (state.getHighScore() > 0) {
                g.setColor(new Color(255, 215, 0));
                g.setFont(MenuRenderer.uiFont(14, false));
                String hsText = "HI: " + state.getHighScore();
                g.drawString(hsText,
                        state.getPanelWidth() - g.getFontMetrics().stringWidth(hsText) -
                        (QUIT_ICON_DIAMETER + QUIT_ICON_PAD + 10), 45);
                g.setColor(Color.WHITE);
                g.setFont(MenuRenderer.uiFont(20, true));
            }

            String waveText = "Wave: " + state.getWave();
            g.drawString(waveText,
                    (state.getPanelWidth() - g.getFontMetrics().stringWidth(waveText)) / 2, 25);
        }
    }

    // ── Difficulty indicator ──────────────────────────────────────────────────

    public void drawDifficultyIndicator(Graphics g, GameState state) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(MenuRenderer.uiFont(12, false));
        GameState.Difficulty d = state.getDifficulty();
        Color c = switch (d) {
            case EASY -> new Color(80, 220, 80, 140);
            case HARD -> new Color(255, 80, 80, 140);
            default   -> new Color(80, 180, 255, 140);
        };
        g2.setColor(c);
        String label = d.getLabel().toUpperCase();
        g2.drawString(label,
                state.getPanelWidth() / 2 - g2.getFontMetrics().stringWidth(label) / 2, 45);
    }

    // ── Power-up indicator ────────────────────────────────────────────────────

    public void drawActivePowerUpIndicator(Graphics g, GameState state) {
        if (state.isRapidFireActive()) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(0, 220, 255));
            g2.setFont(MenuRenderer.uiFont(14, true));
            g2.drawString("RAPID FIRE", 10, 45);
        }
    }

    // ── Top-right pause icon ──────────────────────────────────────────────────

    public void drawQuitIcon(Graphics g, GameState state, java.util.Map<String, Rectangle> activeButtons) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = state.getPanelWidth() - QUIT_ICON_DIAMETER - QUIT_ICON_PAD;
        int y = QUIT_ICON_PAD;
        activeButtons.put("pause_icon", new Rectangle(x, y, QUIT_ICON_DIAMETER, QUIT_ICON_DIAMETER));

        int barTop = y + 4;
        int barH = QUIT_ICON_DIAMETER - 8;
        int barW = 4;
        int gap = 5;
        int totalW = (barW * 2) + gap;
        int startX = x + (QUIT_ICON_DIAMETER - totalW) / 2;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(startX, barTop, barW, barH, 2, 2);
        g2.fillRoundRect(startX + barW + gap, barTop, barW, barH, 2, 2);
    }
}
