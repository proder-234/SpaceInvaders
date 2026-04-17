package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class AboutScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(Color.BLACK); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.WHITE);
        g.drawString("HOW TO PLAY", 240, 160);
        g.drawString("Arrow keys to move, space to shoot.", 170, 220);
        g.drawString("Survive enemy waves and collect power-ups.", 140, 250);
    }
}
