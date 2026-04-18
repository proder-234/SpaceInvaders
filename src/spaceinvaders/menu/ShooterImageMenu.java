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
import java.util.ArrayDeque;

public class ShooterImageMenu extends JMenu {
    private final GameState state;
    private static final String RES_PATH = "/spaceinvaders/resources/Images/";

    public ShooterImageMenu(GameState state) {
        super("Shooter Image");
        this.state = state;

        add(createItem("Smily Default", "ShooterImage.png"));
        add(createItem("Nebula Raider", "Shooter1.jpg"));
        add(createItem("Crimson Comet", "Shooter2.jpg"));
        add(createItem("Phantom Vortex", "Shooter3.jpg"));

        addSeparator();
        add(createCustomItem());
    }

    private JMenuItem createItem(String name, String fileName) {
    JMenuItem item = new JMenuItem(name);
    item.addActionListener(e -> {
        try {
            java.net.URL url = getClass().getResource(RES_PATH + fileName);
            if (url == null) throw new IOException("File missing");
            
            BufferedImage raw = ImageIO.read(url);

            if (fileName.equals("ShooterImage.png")) {
                state.setShooterImage(raw); 
            } else {
                state.setShooterImage(processImage(raw));
            }
        } catch (IOException ex) {
            GameExceptions.handleDefaultImageLoadFailure("shooter", ex);
        }
    });
    return item;
}

    private JMenuItem createCustomItem() {
        JMenuItem item = new JMenuItem("Custom Image");
        item.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(null,
                    "Enter file path or URL for shooter image:");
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

        state.setShooterImage(processImage(raw));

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
        GameExceptions.handleUnexpectedGameError("Custom Shooter Image", ex);
    }
}

    private BufferedImage processImage(BufferedImage source) {
        BufferedImage cleaned = removeBackground(source);
        BufferedImage trimmed = trim(cleaned);
        return scale(trimmed, 50, 60);
    }

    // --- Background Removal Logic (BFS) ---
    private BufferedImage removeBackground(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.setRGB(x, y, src.getRGB(x, y) | 0xFF000000);
            }
        }
        boolean[][] visited = new boolean[h][w];
        ArrayDeque<Point> q = new ArrayDeque<>();
        for (int x = 0; x < w; x++) { check(out, x, 0, visited, q); check(out, x, h-1, visited, q); }
        for (int y = 0; y < h; y++) { check(out, 0, y, visited, q); check(out, w-1, y, visited, q); }

        while (!q.isEmpty()) {
            Point p = q.poll();
            out.setRGB(p.x, p.y, 0x00000000);
            int[] dx = {1, -1, 0, 0}, dy = {0, 0, 1, -1};
            for (int i = 0; i < 4; i++) check(out, p.x+dx[i], p.y+dy[i], visited, q);
        }
        return out;
    }

    private void check(BufferedImage img, int x, int y, boolean[][] v, ArrayDeque<Point> q) {
        if (x<0 || y<0 || x>=img.getWidth() || y>=img.getHeight() || v[y][x]) return;
        int c = img.getRGB(x, y);
        int lum = (((c>>16)&0xFF)*299 + ((c>>8)&0xFF)*587 + (c&0xFF)*114) / 1000;
        if (lum > 35) return; 
        v[y][x] = true;
        q.add(new Point(x, y));
    }

    private BufferedImage trim(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight(), x0=w, y0=h, x1=-1, y1=-1;
        for (int y=0; y<h; y++) {
            for (int x=0; x<w; x++) {
                if (((img.getRGB(x,y)>>24)&0xFF) > 10) {
                    x0=Math.min(x0,x); y0=Math.min(y0,y); x1=Math.max(x1,x); y1=Math.max(y1,y);
                }
            }
        }
        if (x1 == -1) return img;
        BufferedImage res = new BufferedImage(x1-x0+1, y1-y0+1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = res.createGraphics();
        g.drawImage(img, 0, 0, res.getWidth(), res.getHeight(), x0, y0, x1+1, y1+1, null);
        g.dispose();
        return res;
    }

    private BufferedImage scale(BufferedImage src, int w, int h) {
        BufferedImage res = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = res.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double s = Math.min((double)w/src.getWidth(), (double)h/src.getHeight()) * 0.9;
        int nw = (int)(src.getWidth()*s), nh = (int)(src.getHeight()*s);
        g.drawImage(src, (w-nw)/2, (h-nh)/2, nw, nh, null);
        g.dispose();
        return res;
    }
}