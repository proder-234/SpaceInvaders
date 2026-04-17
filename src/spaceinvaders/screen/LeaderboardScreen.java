package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class LeaderboardScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(Color.BLACK); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.YELLOW);
        g.drawString("LEADERBOARD", 245, 180);
        g.setColor(Color.WHITE);
        g.drawString("Top scores will appear here.", 210, 230);
    }
}
