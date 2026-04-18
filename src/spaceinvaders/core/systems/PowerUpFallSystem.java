package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;

public final class PowerUpFallSystem implements ActorSystem {

    @Override
    public void update(GameState state) {
        if (state.getPowerUps().isEmpty()) return;
        int panelH = state.getPanelHeight();
        state.getPowerUps().removeIf(p -> { p.fall(); return p.getY() > panelH; });
    }
}