package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class PauseScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(new Color(0,0,0,180)); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.CYAN);
        g.drawString("PAUSED", 270, 220);
        g.setColor(Color.WHITE);
        g.drawString("Resume / Restart / Quit", 225, 260);
    }
}
