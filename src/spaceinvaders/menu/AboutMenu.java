package spaceinvaders.menu;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import spaceinvaders.core.GameState;
import spaceinvaders.util.SpaceFont;

/**
 * About menu — visible in both Classic and Clusters modes.
 *
 * Pops up a dialog with a first-time-user-friendly explanation of the
 * game: objective, controls (keyboard and mouse), mode differences, and
 * tips. The dialog's text is built dynamically from the current mode so
 * players see information relevant to what they're actually playing.
 *
 * This exists to help players who open the app for the first time
 * understand what's going on without having to dig around for docs.
 */
public class AboutMenu extends JMenu {

    private final GameState state;

    public AboutMenu(GameState state) {
        super("About");
        this.state = state;

        JMenuItem aboutItem = new JMenuItem("About Space Invaders");
        aboutItem.setToolTipText("Game objective, controls, and mode guide.");
        aboutItem.addActionListener(e -> showAboutDialog());
        add(aboutItem);

        JMenuItem controlsItem = new JMenuItem("Keyboard shortcuts");
        controlsItem.setToolTipText("Quick reference for keyboard controls.");
        controlsItem.addActionListener(e -> showShortcutsDialog());
        add(controlsItem);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Main About dialog — full guide, mode-aware.
    // ─────────────────────────────────────────────────────────────────────────
    private void showAboutDialog() {
        GameState.GameMode mode = state.getMode();
        String modeName = (mode == GameState.GameMode.CLASSIC) ? "Classic" : "Clusters";
        String fontFamily = SpaceFont.getDisplayFamily();

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:&quot;").append(fontFamily).append("&quot;,sans-serif; width:480px;'>");
        html.append("<h2 style='color:#2288ff; margin:0 0 8px 0;'>Space Invaders</h2>");
        html.append("<p style='color:#666; margin:0 0 16px 0;'>Current mode: <b>").append(modeName).append("</b></p>");

        html.append("<h3 style='color:#228844; margin:12px 0 4px 0;'>Objective</h3>");
        html.append("<p style='margin:0 0 10px 0;'>");
        html.append("Move your shooter left and right at the bottom of the screen and ");
        html.append("destroy the alien invaders before they reach the bottom.");
        html.append("</p>");

        html.append("<h3 style='color:#228844; margin:12px 0 4px 0;'>Controls</h3>");
        html.append("<div style='margin:0 0 10px 0; border:1px solid #a8b4c4; border-radius:8px; background:#f7fbff; padding:10px 12px;'>");
        html.append("<table cellpadding='4' cellspacing='0' style='width:100%;'>");
        html.append(row("Left / Right arrows", "Move the shooter"));
        html.append(row("Space", "Fire a bullet (hold for continuous fire)"));
        html.append(row("P or Esc", "Pause / resume"));
        html.append(row("||", "Top-right pause button"));
        html.append(row("R / Q", "On pause or game over: restart / quit to title"));
        html.append("</table>");
        html.append("</div>");

        html.append("<h3 style='color:#228844; margin:12px 0 4px 0;'>Game modes</h3>");
        html.append("<p style='margin:0 0 6px 0;'><b>Classic</b> — the original experience:</p>");
        html.append("<ul style='margin:0 0 10px 18px;'>");
        html.append("<li>Invaders spawn one at a time and fall straight down</li>");
        html.append("<li>No lives, no Game Over — practice / casual mode</li>");
        html.append("<li>Invaders don't shoot, no power-ups, no shields</li>");
        html.append("<li>Only the score is tracked (not persisted)</li>");
        html.append("</ul>");
        html.append("<p style='margin:0 0 6px 0;'><b>Clusters</b> — full-featured mode:</p>");
        html.append("<ul style='margin:0 0 10px 18px;'>");
        html.append("<li>Invaders come in grid <i>waves</i> that march side-to-side</li>");
        html.append("<li>Clearing a wave spawns the next, harder one</li>");
        html.append("<li>Invaders shoot back; you have limited lives</li>");
        html.append("<li>Power-up drops: rapid fire, extra life, shield repair</li>");
        html.append("<li>Shields protect you from enemy bullets</li>");
        html.append("<li>High score is saved between sessions</li>");
        html.append("<li>Choose Easy / Normal / Hard difficulty at game start</li>");
        html.append("</ul>");

        html.append("<h3 style='color:#228844; margin:12px 0 4px 0;'>Top menu bar</h3>");
        html.append("<ul style='margin:0 0 10px 18px;'>");
        html.append("<li><b>Shooter Image / Invader Image / Bullet Type</b> — customize visuals</li>");
        html.append("<li><b>Audio</b> — toggle background music and sound effects</li>");
        if (mode == GameState.GameMode.CLUSTERS) {
            html.append("<li><b>Features</b> (Clusters only) — toggle power-up drops and per-type filters. ");
            html.append("Turning off drops also removes shields.</li>");
            html.append("<li><b>High Scores</b> (Clusters only) — view and reset saved scores</li>");
        } else {
            html.append("<li><i>Features and High Scores are hidden in Classic mode.</i></li>");
        }
        html.append("<li><b>About</b> — this dialog + keyboard shortcuts</li>");
        html.append("</ul>");

        if (mode == GameState.GameMode.CLUSTERS) {
            html.append("<h3 style='color:#228844; margin:12px 0 4px 0;'>Tips</h3>");
            html.append("<ul style='margin:0 0 0 18px;'>");
            html.append("<li>Use shields for cover — but they degrade over time</li>");
            html.append("<li>Grab power-ups quickly; they fall fast</li>");
            html.append("<li>Rapid-fire lets you shoot through dense formations</li>");
            html.append("<li>Don't let invaders reach the bottom — costs a life</li>");
            html.append("</ul>");
        }

        html.append("</body></html>");

        JOptionPane.showMessageDialog(
                null,
                buildHtmlPane(html.toString()),
                "About Space Invaders",
                JOptionPane.PLAIN_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Short "Shortcuts" dialog — compact reference, always the same.
    // ─────────────────────────────────────────────────────────────────────────
    private void showShortcutsDialog() {
        String fontFamily = SpaceFont.getDisplayFamily();
        String html =
            "<html><body style='font-family:&quot;" + fontFamily + "&quot;,sans-serif; width:360px;'>" +
            "<h3 style='color:#2288ff; margin:0 0 8px 0;'>Keyboard Shortcuts</h3>" +
            "<div style='margin:0; border:1px solid #a8b4c4; border-radius:8px; background:#f7fbff; padding:10px 12px;'>" +
            "<table cellpadding='4' cellspacing='0' style='width:100%;'>" +
            row("Left / Right",   "Move shooter") +
            row("Space",          "Fire") +
            row("P or Esc",       "Pause / resume") +
            row("R",               "Restart (on pause / game over)") +
            row("Q",               "Quit to title (on pause / game over)") +
            "<tr><td colspan='2' style='padding-top:10px;'><b>Title screen</b></td></tr>" +
            row("C",              "Start Classic mode") +
            row("Enter",          "Open Clusters difficulty picker") +
            "<tr><td colspan='2' style='padding-top:10px;'><b>Difficulty screen</b></td></tr>" +
            row("Left / Right",   "Cycle difficulty") +
            row("Enter",          "Start") +
            row("Esc or B",       "Back to title") +
            "</table>" +
            "</div>" +
            "</body></html>";

        JOptionPane.showMessageDialog(
                null,
                buildHtmlPane(html),
                "Keyboard Shortcuts",
                JOptionPane.PLAIN_MESSAGE);
    }

    private static String row(String key, String desc) {
        String fontFamily = SpaceFont.getDisplayFamily();
        return "<tr><td style='font-family:&quot;" + fontFamily + "&quot;,monospace;'><b>" + key
                + "</b></td><td>" + desc + "</td></tr>";
    }

    private static JComponent buildHtmlPane(String html) {
        JEditorPane pane = new JEditorPane("text/html", html);
        pane.setEditable(false);
        pane.setBorder(new EmptyBorder(4, 4, 4, 4));
        pane.setBackground(UIManager.getColor("Panel.background"));
        pane.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(pane);
        scroll.setPreferredSize(new Dimension(540, 500));
        scroll.setBorder(null);
        return scroll;
    }
}
