package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class TitleScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(Color.BLACK); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.WHITE);
        g.drawString("SPACE INVADERS", 220, 180);
        g.drawString("START / CLASSIC", 240, 240);
    }
}
