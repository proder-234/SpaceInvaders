package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;

public final class ShooterMovementSystem implements ActorSystem {
    private static final int STEP = 5;

    @Override
    public void update(GameState state) {
        int x = state.getShooterX();
        if (state.isMoveLeft()  && x > 0)
            state.setShooterX(x - STEP);
        if (state.isMoveRight() && x < state.getPanelWidth() - state.getShooterWidth())
            state.setShooterX(x + STEP);
    }
}