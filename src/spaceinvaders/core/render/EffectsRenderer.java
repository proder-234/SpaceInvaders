package spaceinvaders.core.render;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Explosion;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EffectsRenderer — draws particle explosions, screen shake, and wave banners.
 */
public class EffectsRenderer {

    private static final int PARTICLE_COUNT = 8;
    private static final double[][] PARTICLE_ANGLES = new double[PARTICLE_COUNT][];

    static {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            double angle = 2 * Math.PI * i / PARTICLE_COUNT;
            PARTICLE_ANGLES[i] = new double[]{Math.cos(angle), Math.sin(angle)};
        }
    }

    // ── Explosions ────────────────────────────────────────────────────────────

    public void drawExplosions(Graphics g, GameState state) {
        List<Explosion> copy;
        synchronized (state.getLock()) {
            copy = new ArrayList<>(state.getExplosions());
        }
        if (copy.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Explosion ex : copy) {
            float progress = ex.getProgress();
            int alpha = (int) (255 * (1 - progress));
            Color base = ex.getColor();

            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha));

            float radius = 5 + progress * 25;
            int pSize = Math.max(2, (int) (6 * (1 - progress)));

            for (double[] dir : PARTICLE_ANGLES) {
                int px = ex.getX() + (int) (dir[0] * radius);
                int py = ex.getY() + (int) (dir[1] * radius);
                g2.fillOval(px - pSize / 2, py - pSize / 2, pSize, pSize);
            }

            int glowSize = (int) (10 * (1 - progress));
            if (glowSize > 0) {
                g2.setColor(new Color(255, 255, 200, alpha / 2));
                g2.fillOval(ex.getX() - glowSize / 2, ex.getY() - glowSize / 2, glowSize, glowSize);
            }
        }
    }

    // ── Wave announcement banner ──────────────────────────────────────────────

    public void drawWaveAnnouncement(Graphics g, GameState state) {
        long startTime = state.getWaveAnnouncementStartTime();
        if (startTime == 0) return;

        long elapsed = System.currentTimeMillis() - startTime;
        long duration = 2000;
        if (elapsed > duration) return;

        float progress = elapsed / (float) duration;
        int alpha;
        float scale;

        if (progress < 0.15f) {
            float t = progress / 0.15f;
            alpha = (int) (255 * t);
            scale = 0.5f + 0.5f * t;
        } else if (progress < 0.7f) {
            alpha = 255;
            scale = 1.0f;
        } else {
            float t = (progress - 0.7f) / 0.3f;
            alpha = (int) (255 * (1 - t));
            scale = 1.0f + 0.3f * t;
        }

        Graphics2D g2 = (Graphics2D) g;
        int cx = state.getPanelWidth() / 2;
        int cy = state.getPanelHeight() / 2;
        String text = "WAVE " + state.getAnnouncedWave();

        g2.setFont(MenuRenderer.uiFont((int) (44 * scale), true));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(text);

        g2.setColor(new Color(0, 0, 0, Math.max(0, alpha / 3)));
        g2.fillRoundRect(cx - tw / 2 - 20, cy - fm.getAscent() - 10, tw + 40, fm.getHeight() + 20, 16, 16);

        g2.setColor(new Color(0, 220, 255, Math.max(0, Math.min(255, alpha))));
        g2.drawString(text, cx - tw / 2, cy);
    }
}
