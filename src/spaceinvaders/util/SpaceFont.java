package spaceinvaders.util;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Centralized font selection for the project.
 *
 * Prefers a NASA-style family when available, with robust fallbacks.
 */
public final class SpaceFont {

    private static final String[] BUNDLED_FONT_PATHS = {
        "/spaceinvaders/resources/Fonts/NasalizationRg.otf",
        "/spaceinvaders/resources/Fonts/nasalization/Nasalization Rg.otf"
    };

    private static final String[] PREFERRED_FAMILIES = {
        "Nasalization",
        "Nasalization Rg",
        "NASA",
        "Orbitron",
        "Eurostile",
        "Bank Gothic",
        "Monospaced"
    };

    private static volatile Font nasalizationFont;
    private static volatile String displayFamily;

    private SpaceFont() {}

    public static String getDisplayFamily() {
        if (displayFamily != null) {
            return displayFamily;
        }
        synchronized (SpaceFont.class) {
            if (displayFamily != null) {
                return displayFamily;
            }
            tryRegisterBundledFont();
            displayFamily = pickFirstAvailable();
            return displayFamily;
        }
    }

    public static Font uiFont(int style, int size) {
        Font customFont = getNasalizationFont(size);
        if (customFont != null) {
            return customFont.deriveFont(style, (float) size);
        }
        return new Font(getDisplayFamily(), style, size);
    }

    /**
     * Get the bundled Nasalization font directly, if available.
     */
    private static Font getNasalizationFont(int size) {
        if (nasalizationFont != null) {
            return nasalizationFont;
        }
        synchronized (SpaceFont.class) {
            if (nasalizationFont != null) {
                return nasalizationFont;
            }
            nasalizationFont = loadBundledFont();
            return nasalizationFont;
        }
    }

    public static void installGlobalUIFont() {
        FontUIResource base = new FontUIResource(uiFont(Font.PLAIN, 13));
        UIDefaults defaults = UIManager.getDefaults();
        Enumeration<Object> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, base);
            }
        }
    }

    private static void tryRegisterBundledFont() {
        Font loaded = loadBundledFont();
        if (loaded != null) {
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
        }
    }

    private static Font loadBundledFont() {
        for (String path : BUNDLED_FONT_PATHS) {
            try (InputStream in = SpaceFont.class.getResourceAsStream(path)) {
                if (in == null) {
                    continue;
                }
                // Try TRUETYPE_FONT first, then fall back to other formats
                try {
                    return Font.createFont(Font.TRUETYPE_FONT, in);
                } catch (FontFormatException e1) {
                    // Reset stream and try again if needed
                    try (InputStream in2 = SpaceFont.class.getResourceAsStream(path)) {
                        return Font.createFont(Font.TRUETYPE_FONT, in2);
                    }
                }
            } catch (IOException | FontFormatException ignored) {
                // Keep trying other bundled paths
            }
        }
        return null;
    }

    private static String pickFirstAvailable() {
        Set<String> installed = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : PREFERRED_FAMILIES) {
            if (installed.contains(candidate)) {
                return candidate;
            }
        }
        return "Monospaced";
    }
}