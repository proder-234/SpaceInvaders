package spaceinvaders.menu;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import spaceinvaders.core.GameState;
import spaceinvaders.util.HighScoreManager;
import spaceinvaders.util.SpaceFont;

public class HighScoresMenu extends JMenu {
    private final GameState state;

    public HighScoresMenu(GameState state) {
        super("High Scores");
        this.state = state;
        add(createViewItem());
        add(createClearItem());
    }

    private JMenuItem createViewItem() {
        JMenuItem item = new JMenuItem("View Leaderboard");
        item.addActionListener(e -> showLeaderboard());
        return item;
    }

    private JMenuItem createClearItem() {
        JMenuItem item = new JMenuItem("Clear Scores");
        item.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null,
                "Are you sure you want to clear all high scores?",
                "Clear High Scores", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION)
                state.getHighScoreManager().clear();
        });
        return item;
    }

    private void showLeaderboard() {
        HighScoreManager manager = state.getHighScoreManager();
        List<Integer> scores = manager.getScores();
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(220, 180));
        JLabel title = new JLabel("Top 5 High Scores", SwingConstants.CENTER);
        title.setFont(SpaceFont.uiFont(Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);
        if (scores.isEmpty()) {
            JLabel empty = new JLabel("No scores yet. Play a game!", SwingConstants.CENTER);
            empty.setFont(SpaceFont.uiFont(Font.PLAIN, 13));
            panel.add(empty, BorderLayout.CENTER);
        } else {
            JPanel listPanel = new JPanel(new GridLayout(scores.size(), 1, 0, 4));
            for (int i = 0; i < scores.size(); i++) {
                JLabel lbl = new JLabel(String.format("  #%d   %,d", i+1, scores.get(i)));
                lbl.setFont(SpaceFont.uiFont(Font.PLAIN, 15));
                if (i == 0) lbl.setForeground(new Color(200, 170, 0));
                listPanel.add(lbl);
            }
            panel.add(listPanel, BorderLayout.CENTER);
        }
        JOptionPane.showMessageDialog(null, panel, "Leaderboard",
            JOptionPane.PLAIN_MESSAGE);
    }
}