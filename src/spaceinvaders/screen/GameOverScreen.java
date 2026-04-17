package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class GameOverScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(Color.BLACK); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.RED);
        g.drawString("GAME OVER", 250, 220);
        g.setColor(Color.WHITE);
        g.drawString("Score: " + state.getScore(), 260, 260);
    }
}
