package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;

public interface CollisionHandler {
    void check(GameState state);
}
