package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class MenuManager {
    private final Map<GameState.Screen, MenuScreen> screens = new HashMap<>();

    public MenuManager() {
        screens.put(GameState.Screen.TITLE, new TitleScreen());
        screens.put(GameState.Screen.DIFFICULTY, new DifficultyScreen());
        screens.put(GameState.Screen.ABOUT, new AboutScreen());
    }

    public void render(Graphics g, GameState state) {
        MenuScreen screen = screens.get(state.getScreen());
        if (screen != null) screen.render(g, state);
    }

    public void onMouseMoved(MouseEvent e, GameState state) {
        MenuScreen screen = screens.get(state.getScreen());
        if (screen != null) screen.onMouseMoved(e, state);
    }

    public void onMouseClicked(MouseEvent e, GameState state) {
        MenuScreen screen = screens.get(state.getScreen());
        if (screen != null) screen.onMouseClicked(e, state);
    }
}
