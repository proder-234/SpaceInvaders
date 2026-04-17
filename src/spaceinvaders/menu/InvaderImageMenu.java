package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import spaceinvaders.util.GameExceptions;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Menu for selecting the invader skin.
 * Offers classic vector sprites, a default bundled PNG, a single
 * generated scout skin, and a custom image picker.
 */
public class InvaderImageMenu extends JMenu {

    private static final int SKIN_SIZE = 40;
    private static final Color SCOUT_TINT = new Color(220, 40, 40);
    private static final Color FROG_TINT = new Color(90, 220, 120);
    private final GameState state;

    public InvaderImageMenu(GameState state) {
        super("Invader Image");
        this.state = state;

        add(createScoutItem());
        add(createFrogItem());
        add(createSpriteSetItem());
        add(createBundledInvaderItem());
    }

    private JMenuItem createScoutItem() {
        JMenuItem item = new JMenuItem("Scout");
        item.addActionListener(e -> {
            state.setInvaderImage(generateScoutImage(SCOUT_TINT));
            state.setUseInvaderImage(true);
        });
        return item;
    }

    private JMenuItem createFrogItem() {
        JMenuItem item = new JMenuItem("Cute Frog");
        item.addActionListener(e -> {
            state.setInvaderImage(generateFrogImage(FROG_TINT));
            state.setUseInvaderImage(true);
        });
        return item;
    }

    private JMenuItem createSpriteSetItem() {
        JMenuItem item = new JMenuItem("Sprites (Elite, Grunt, Sprite)");
        item.addActionListener(e -> state.setUseInvaderImage(false));
        return item;
    }

    private JMenuItem createBundledInvaderItem() {
        JMenuItem item = new JMenuItem("Default");
        item.addActionListener(e -> loadBundledInvaderImage());
        return item;
    }

    private Image generateScoutImage(Color tint) {
        int s = SKIN_SIZE;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(tint);
        g2.fillOval(s / 6, 0, 2 * s / 3, s / 2);
        g2.fillRoundRect(s / 8, s / 3, 3 * s / 4, s / 3, 8, 8);

        int legW = s / 7;
        for (int i = 0; i < 3; i++) {
            int lx = s / 5 + i * (s / 4);
            g2.fillRoundRect(lx, s * 2 / 3, legW, s / 3, 4, 4);
        }

        g2.setColor(Color.WHITE);
        g2.fillOval(s / 3 - 4, s / 6, 7, 7);
        g2.fillOval(2 * s / 3 - 4, s / 6, 7, 7);
        g2.setColor(Color.BLACK);
        g2.fillOval(s / 3 - 2, s / 6 + 2, 3, 3);
        g2.fillOval(2 * s / 3 - 2, s / 6 + 2, 3, 3);

        g2.dispose();
        return img;
    }

    private Image generateFrogImage(Color tint) {
        int s = SKIN_SIZE;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(tint);

        // Body
        g2.fillOval(s / 6, s / 4, 2 * s / 3, s / 2);

        // Head bump
        g2.fillRoundRect(s / 4, s / 5, s / 2, s / 4, 10, 10);

        // Feet
        g2.fillOval(s / 6, 2 * s / 3, s / 4, s / 5);
        g2.fillOval(7 * s / 12, 2 * s / 3, s / 4, s / 5);

        // Eyes
        g2.setColor(new Color(130, 255, 150));
        g2.fillOval(s / 4, s / 8, s / 5, s / 5);
        g2.fillOval(11 * s / 20, s / 8, s / 5, s / 5);
        g2.setColor(Color.WHITE);
        g2.fillOval(s / 4 + 2, s / 8 + 2, s / 7, s / 7);
        g2.fillOval(11 * s / 20 + 2, s / 8 + 2, s / 7, s / 7);
        g2.setColor(Color.BLACK);
        g2.fillOval(s / 4 + 6, s / 8 + 6, 3, 3);
        g2.fillOval(11 * s / 20 + 6, s / 8 + 6, 3, 3);

        // Smile
        g2.setStroke(new BasicStroke(2f));
        g2.drawArc(s / 3, s / 2, s / 3, s / 6, 200, 140);

        g2.dispose();
        return img;
    }

    private void loadBundledInvaderImage() {
        try {
            java.net.URL url = getClass().getResource("/spaceinvaders/resources/Images/InvaderImage.png");
            if (url == null) {
                throw new IOException("Bundled invader image missing: InvaderImage.png");
            }
            Image img = ImageIO.read(url);
            if (img == null) {
                GameExceptions.handleImageFileReadFailure("InvaderImage.png",
                        new IOException("Bundled image decoded as null"));
                return;
            }
            state.setInvaderImage(img);
            state.setUseInvaderImage(true);
        } catch (IOException ex) {
            GameExceptions.handleDefaultImageLoadFailure("invader", ex);
        }
    }
}
