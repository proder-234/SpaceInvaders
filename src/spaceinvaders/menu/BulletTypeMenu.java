package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import spaceinvaders.util.GameExceptions;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.*;

public class BulletTypeMenu extends JMenu {
    private final GameState state;
    private final ButtonGroup styleGroup = new ButtonGroup();

    public BulletTypeMenu(GameState state) {
        super("Bullet Type");
        this.state = state;
        addStyleItem(GameState.BulletStyle.TRIANGLE);
        addStyleItem(GameState.BulletStyle.LASER);
        addStyleItem(GameState.BulletStyle.ORB);
        MenuLayout.sectionGap(this);
        add(createCustomImageItem());
    }

    private void addStyleItem(GameState.BulletStyle style) {
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(style.getLabel());
        item.setSelected(state.getBulletStyle() == style);
        item.addActionListener(e -> state.setBulletStyle(style));
        styleGroup.add(item);
        add(item);
    }

    private JMenuItem createCustomImageItem() {
        JMenuItem item = new JMenuItem("Custom Image");
        item.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(
                    null, "Enter file path or URL for bullet image:");
            if (input == null || input.trim().isEmpty())
                return;
            loadCustomImage(input.trim());
        });
        return item;
    }

    private void loadCustomImage(String input) {
        try {
            Image img;
            if (input.startsWith("http://") || input.startsWith("https://")) {
                URI uri = new URI(input);
                HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; SpaceInvaders/1.0)");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                try (var stream = conn.getInputStream()) {
                    img = ImageIO.read(stream);
                }

                if (img == null) {
                    GameExceptions.handleImageUrlInvalid(input);
                    return;
                }
            } else {
                File f = new File(input);
                if (!f.exists())
                    throw new FileNotFoundException("File not found: " + input);
                img = ImageIO.read(f);
                if (img == null) {
                    GameExceptions.handleImageFileReadFailure(input,
                            new IOException("File decoded as null — not a recognised image format"));
                    return;
                }
            }
            state.setBulletImage(img);
            state.setBulletStyle(GameState.BulletStyle.IMAGE);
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
            GameExceptions.handleUnexpectedGameError("Custom Bullet Image", ex);
        }
    }
}