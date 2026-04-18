package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import spaceinvaders.util.GameExceptions;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;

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

        addSeparator();
        add(createCustomItem());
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

    private JMenuItem createCustomItem() {
        JMenuItem item = new JMenuItem("Custom Image");
        item.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(null,
                    "Enter file path or URL for invader image:");
            if (input == null || input.trim().isEmpty()) return;
            loadCustomImage(input.trim());
        });
        return item;
    }

    private void loadCustomImage(String input) {
        try {
            BufferedImage raw;
            if (input.startsWith("http://") || input.startsWith("https://")) {
                URI uri = new URI(input);
                HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; SpaceInvaders/1.0)");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                try (var stream = conn.getInputStream()) {
                    raw = ImageIO.read(stream);
                }

                if (raw == null) {
                    GameExceptions.handleImageUrlInvalid(input);
                    return;
                }
            } else {
                File file = new File(input);
                if (!file.exists()) throw new FileNotFoundException("File not found: " + input);
                raw = ImageIO.read(file);
                if (raw == null) {
                    GameExceptions.handleImageFileReadFailure(input,
                            new IOException("File decoded as null — not a recognised image format"));
                    return;
                }
            }

            state.setInvaderImage(scaleToInvaderSize(raw));
            state.setUseInvaderImage(true);

        } catch (URISyntaxException ex) {
            GameExceptions.handleImageUrlSyntaxError(input, ex);
        } catch (MalformedURLException ex) {
            GameExceptions.handleImageMalformedUrl(input, ex);
        } catch (FileNotFoundException ex) {
            GameExceptions.handleImageFileNotFound(ex);
        } catch (IOException ex) {
            if (input.startsWith("http")) {
                GameExceptions.handleImageUrlLoadFailure(input, ex);
            } else {
                GameExceptions.handleImageFileReadFailure(input, ex);
            }
        } catch (Exception ex) {
            GameExceptions.handleUnexpectedGameError("Custom Invader Image", ex);
        }
    }

    /** Scales the raw image to the standard invader tile size. */
    private BufferedImage scaleToInvaderSize(BufferedImage src) {
        int s = SKIN_SIZE;
        BufferedImage res = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = res.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.min((double) s / src.getWidth(),
                                (double) s / src.getHeight()) * 0.9;
        int nw = (int) (src.getWidth()  * scale);
        int nh = (int) (src.getHeight() * scale);
        g.drawImage(src, (s - nw) / 2, (s - nh) / 2, nw, nh, null);
        g.dispose();
        return res;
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