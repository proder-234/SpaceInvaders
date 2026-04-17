package spaceinvaders.core.render;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.*;

import java.awt.*;
import java.awt.image.ImageObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * GameRenderer — draws all in-game world entities:
 *   shooter, invaders (with new PHANTOM and TITAN sprite types),
 *   player bullets, enemy bullets, shields, power-ups.
 */
public class GameRenderer {

    public GameRenderer() {}

    // ── Invader color constants (matches PaintingActions palette) ─────────────
    private static final Color ICON_IRON_COMET     = new Color(95, 130, 100);
    private static final Color ICON_SCOUT_INVADER  = new Color(220, 40, 40);
    private static final Color ICON_DEFAULT_YELLOW = new Color(230, 180, 30);

    // ── Shooter ───────────────────────────────────────────────────────────────

    public void drawShooter(Graphics g, GameState state, ImageObserver observer) {
        g.drawImage(
                state.getShooterImage(),
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight(),
                observer);
    }

    // ── Invaders ──────────────────────────────────────────────────────────────

    public void drawInvaders(Graphics g, GameState state, ImageObserver observer) {
        List<Invader> invadersCopy;
        synchronized (state.getLock()) {
            invadersCopy = new ArrayList<>(state.getInvaders());
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Image invaderImg = state.isUseInvaderImage() ? state.getInvaderImage() : null;

        for (Invader invader : invadersCopy) {
            int x = invader.getX();
            int y = invader.getY();
            int s = invader.getSize();

            if (invaderImg != null) {
                g2.drawImage(invaderImg, x, y, s, s, observer);
            } else {
                g2.setColor(invader.getType().getColor());
                switch (invader.getType()) {
                    case TITAN:
                        g2.setColor(ICON_DEFAULT_YELLOW);
                        drawSoldierSprite(g2, x, y, s);
                        break;
                    case PHANTOM:
                        drawPhantomSprite(g2, x, y, s);
                        break;
                    case ELITE:
                        drawEliteSprite(g2, x, y, s);
                        break;
                    case SOLDIER:
                        drawSoldierSprite(g2, x, y, s);
                        break;
                    case GRUNT:
                        drawGruntSprite(g2, x, y, s);
                        break;
                }
            }
        }
    }

    // ── Invader sprites ───────────────────────────────────────────────────────

    void drawEliteSprite(Graphics2D g2, int x, int y, int s) {
        int cx = x + s / 2;
        int[] xPts = {cx, x + s, cx + s / 4, cx - s / 4, x};
        int[] yPts = {y, y + s / 2, y + s, y + s, y + s / 2};
        g2.fillPolygon(xPts, yPts, 5);
        g2.setColor(Color.WHITE);
        g2.fillOval(x + s / 4 - 3, y + s / 3, 6, 6);
        g2.fillOval(x + 3 * s / 4 - 3, y + s / 3, 6, 6);
    }

    void drawSoldierSprite(Graphics2D g2, int x, int y, int s) {
        g2.fillRoundRect(x + s / 6, y + s / 6, 2 * s / 3, 2 * s / 3, 8, 8);
        g2.fillRect(x, y + s / 3, s / 5, s / 3);
        g2.fillRect(x + s - s / 5, y + s / 3, s / 5, s / 3);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + s / 4, y + s / 3, 5, 5);
        g2.fillOval(x + 3 * s / 4 - 5, y + s / 3, 5, 5);
    }

    void drawPhantomSprite(Graphics2D g2, int x, int y, int s) {
        int[] xPts = {
            x + s / 2,       x + (7 * s) / 8, x + (5 * s) / 6, x + s,
            x + (4 * s) / 5, x + (3 * s) / 4, x + s / 4,        x + s / 5,
            x,               x + s / 6,        x + s / 8
        };
        int[] yPts = {
            y,               y + s / 4,        y + s / 2,        y + (3 * s) / 4,
            y + (5 * s) / 6, y + s,            y + s,            y + (5 * s) / 6,
            y + (3 * s) / 4, y + s / 2,        y + s / 4
        };
        g2.fillPolygon(xPts, yPts, xPts.length);
        g2.setColor(Color.WHITE);
        g2.fillOval(x + s / 3 - 3, y + s / 3 - 2, 6, 6);
        g2.fillOval(x + (2 * s) / 3 - 3, y + s / 3 - 2, 6, 6);
    }

    void drawGruntSprite(Graphics2D g2, int x, int y, int s) {
        g2.fillOval(x + s / 6, y, 2 * s / 3, 2 * s / 3);
        int legW = s / 6;
        for (int i = 0; i < 3; i++) {
            g2.fillRoundRect(x + s / 6 + i * (s / 3 - legW / 2), y + s / 2, legW, s / 2, 4, 4);
        }
        g2.setColor(Color.WHITE);
        g2.fillOval(x + s / 3 - 3, y + s / 5, 5, 5);
        g2.fillOval(x + 2 * s / 3 - 3, y + s / 5, 5, 5);
    }

    void drawScoutSprite(Graphics2D g2, int x, int y, int s) {
        g2.fillOval(x + s / 6, y, 2 * s / 3, s / 2);
        g2.fillRoundRect(x + s / 8, y + s / 3, 3 * s / 4, s / 3, 8, 8);
        int legW = s / 7;
        for (int i = 0; i < 3; i++) {
            int lx = x + s / 5 + i * (s / 4);
            g2.fillRoundRect(lx, y + s * 2 / 3, legW, s / 3, 4, 4);
        }
        g2.setColor(Color.WHITE);
        g2.fillOval(x + s / 3 - 4, y + s / 6, 7, 7);
        g2.fillOval(x + 2 * s / 3 - 4, y + s / 6, 7, 7);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + s / 3 - 2, y + s / 6 + 2, 3, 3);
        g2.fillOval(x + 2 * s / 3 - 2, y + s / 6 + 2, 3, 3);
    }

    // ── Player bullets ────────────────────────────────────────────────────────

    public void drawBullets(Graphics g, GameState state) {
        List<Bullet> bulletsCopy;
        synchronized (state.getLock()) {
            bulletsCopy = new ArrayList<>(state.getBullets());
        }

        Graphics2D g2 = (Graphics2D) g;
        GameState.BulletStyle style = state.getBulletStyle();
        Image bulletImage = state.getBulletImage();

        for (Bullet bullet : bulletsCopy) {
            int x = bullet.getX();
            int y = bullet.getY();

            if (style == GameState.BulletStyle.IMAGE && bulletImage != null) {
                g2.drawImage(bulletImage, x - 6, y - 4, 12, 16, null);
                continue;
            }

            switch (style) {
                case LASER:
                    g2.setColor(new Color(80, 220, 255));
                    g2.fillRoundRect(x - 2, y - 1, 4, 12, 4, 4);
                    g2.setColor(new Color(180, 255, 255));
                    g2.drawRoundRect(x - 2, y - 1, 4, 12, 4, 4);
                    break;
                case ORB:
                    g2.setColor(new Color(255, 220, 80));
                    g2.fillOval(x - 5, y, 10, 10);
                    g2.setColor(new Color(255, 255, 180));
                    g2.drawOval(x - 5, y, 10, 10);
                    break;
                case IMAGE:
                case TRIANGLE:
                default:
                    g2.setColor(Color.YELLOW);
                    int[] xPoints = {x, x - 5, x + 5};
                    int[] yPoints = {y, y + 10, y + 10};
                    g2.fillPolygon(xPoints, yPoints, 3);
                    break;
            }
        }
    }

    // ── Enemy bullets ─────────────────────────────────────────────────────────

    public void drawEnemyBullets(Graphics g, GameState state) {
        List<EnemyBullet> copy;
        synchronized (state.getLock()) {
            copy = new ArrayList<>(state.getEnemyBullets());
        }
        g.setColor(Color.RED);
        for (EnemyBullet bullet : copy) {
            int[] xPts = {bullet.getX(), bullet.getX() - 4, bullet.getX() + 4};
            int[] yPts = {bullet.getY() + 10, bullet.getY(), bullet.getY()};
            g.fillPolygon(xPts, yPts, 3);
        }
    }

    // ── Shields ───────────────────────────────────────────────────────────────

    public void drawShields(Graphics g, GameState state) {
        List<Shield> copy;
        synchronized (state.getLock()) {
            copy = new ArrayList<>(state.getShields());
        }
        for (Shield s : copy) {
            float ratio = (float) s.getHealth() / s.getMaxHealth();
            int r  = (int) (255 * (1 - ratio));
            int gr = (int) (220 * ratio);
            g.setColor(new Color(r, gr, 0));
            g.fillRect(s.getX(), s.getY(), s.getWidth(), s.getHeight());
        }
    }

    // ── Power-ups ─────────────────────────────────────────────────────────────

    public void drawPowerUps(Graphics g, GameState state) {
        List<PowerUp> copy;
        synchronized (state.getLock()) {
            copy = new ArrayList<>(state.getPowerUps());
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (PowerUp p : copy) {
            int x = p.getX();
            int y = p.getY();
            int s = p.getSize();

            g2.setColor(p.getType().getColor());
            g2.fillOval(x - s / 2, y - s / 2, s, s);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x - s / 2, y - s / 2, s, s);

            // Use Dialog font for emoji symbols
            g2.setFont(new Font("Dialog", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            String symbol = p.getType().getLabel();
            int tx = x - fm.stringWidth(symbol) / 2;
            int ty = y + fm.getAscent() / 2 - 2;
            g2.drawString(symbol, tx, ty);
        }
    }
}
