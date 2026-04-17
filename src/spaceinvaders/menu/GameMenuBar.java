package spaceinvaders.menu;

import spaceinvaders.core.GameState;

import javax.swing.*;

/**
 * Top-level menu bar.
 *
 * Visibility of the Features and High-Scores menus is mode-dependent: both
 * are hidden when the player selects CLASSIC mode on the title screen,
 * since the original spaceinvaders project did not have those concepts.
 * The menus are restored when CLUSTERS mode is selected.
 *
 * {@link #refreshVisibility()} is wired via
 * {@link GameState#setOnModeChanged(Runnable)} in {@code Main}, so a mode
 * flip on the title screen updates the menu bar in real time without
 * needing GameState to depend on Swing.
 */
public class GameMenuBar extends JMenuBar {

    private final GameState state;
    private final JMenu featuresMenu;
    private final JMenu highScoresMenu;
    private final JMenu aboutMenu;

    public GameMenuBar(GameState state) {
        this.state = state;

        add(new ShooterImageMenu(state));
        add(new InvaderImageMenu(state));
        add(new BulletTypeMenu(state));
        add(new AudioMenu(state));

        featuresMenu = new FeaturesMenu(state);
        add(featuresMenu);

        highScoresMenu = new HighScoresMenu(state);
        add(highScoresMenu);

        // About menu is visible in BOTH Classic and Clusters — its whole
        // point is to explain the current mode to a first-time user.
        aboutMenu = new AboutMenu(state);
        add(aboutMenu);

        // Apply the initial visibility state immediately so the bar is
        // consistent with the mode even before the first mode change.
        refreshVisibility();
    }

    /**
     * Hide the Features and High-Scores menus in CLASSIC mode, show them in
     * CLUSTERS. Called from the onModeChanged callback registered in Main,
     * and once from the constructor.
     */
    public void refreshVisibility() {
        boolean clusters = state.getMode() == GameState.GameMode.CLUSTERS;
        featuresMenu.setVisible(clusters);
        highScoresMenu.setVisible(clusters);
        // Force the bar to re-layout so the hidden menus don't leave gaps.
        revalidate();
        repaint();
    }
}
