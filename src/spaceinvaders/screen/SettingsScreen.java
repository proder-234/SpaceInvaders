package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;

public class SettingsScreen implements MenuScreen {
    @Override
    public void render(Graphics g, GameState state) {
        g.setColor(Color.BLACK); g.fillRect(0,0,state.getPanelWidth(),state.getPanelHeight());
        g.setColor(Color.WHITE);
        g.drawString("SETTINGS", 260, 180);
        g.drawString("Bullet style / images / toggles", 190, 230);
    }
}
