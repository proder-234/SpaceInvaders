package spaceinvaders.core;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import spaceinvaders.util.GameExceptions;

/**
 * Handles the initial loading of default game textures at startup.
 */
public class ImageSelection {

    /**
     * Called during game initialization to set the primary images.
     */
    public void setGameImages(GameState state) {
        // Load the primary shooter image
        state.setShooterImage(loadImage("/spaceinvaders/resources/Images/ShooterImage.png", "Shooter"));
        
        // Load the primary invader image
        state.setInvaderImage(loadImage("/spaceinvaders/resources/Images/InvaderImage.png", "Invader"));
    }

    /**
     * Minimal loader that grabs resources from the classpath.
     * Logic for processing alternatives (Shooter1, 2, 3) is now in ShooterImageMenu.
     */
    private Image loadImage(String path, String type) {
        try {
            java.net.URL resource = getClass().getResource(path);
            if (resource == null) {
                throw new IOException("Resource path not found: " + path);
            }
            return ImageIO.read(resource);
        } catch (IOException e) {
            GameExceptions.showErrorDialog("Failed to load default " + type + " image: " + e.getMessage());
            // Fallback to a basic generated shape if the file is physically missing
            return createFallback(type);
        }
    }

    /**
     * Emergency fallback to ensure the game remains playable if resources are missing.
     */
    private Image createFallback(String type) {
        BufferedImage img = new BufferedImage(50, 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(type.equals("Invader") ? Color.RED : Color.GREEN);
        g.fillPolygon(new int[]{25, 0, 50}, new int[]{0, 60, 60}, 3);
        g.dispose();
        return img;
    }
}