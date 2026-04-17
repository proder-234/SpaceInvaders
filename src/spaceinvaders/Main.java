package spaceinvaders;

import spaceinvaders.core.SpaceInvadersUI;
import spaceinvaders.menu.GameMenuBar;
import spaceinvaders.util.SpaceFont;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SpaceFont.installGlobalUIFont();

            // 1. Initialize the Frame
            JFrame frame = new JFrame("Space Invaders with Images");

            // 2. Initialize the Game UI
            SpaceInvadersUI game = new SpaceInvadersUI();

            // 3. Setup the Layout
            frame.add(game);

            // 4. Setup the Menu Bar
            GameMenuBar menuBar = new GameMenuBar(game.getGameState());
            frame.setJMenuBar(menuBar);
            // Hook mode-change callback so the menu bar refreshes (hiding
            // the Features / High-Scores menus in Classic mode) the moment
            // the player picks a mode on the title screen.
            game.getGameState().setOnModeChanged(() ->
                SwingUtilities.invokeLater(menuBar::refreshVisibility));

            // 5. Finalize Window Settings
            frame.setSize(600, 700);
            frame.setResizable(false);

            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    game.shutdown();
                    frame.dispose();
                    System.exit(0);
                }
            });

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            frame.setResizable(true);
        });
    }
}
