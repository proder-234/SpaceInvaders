package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import java.awt.*;
import java.awt.event.MouseEvent;

public interface MenuScreen {
    void render(Graphics g, GameState state);
    default void onMouseMoved(MouseEvent e, GameState state) {}
    default void onMouseClicked(MouseEvent e, GameState state) {}
}
