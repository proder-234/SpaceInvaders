package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.PowerUp;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.List;

public final class PowerUpPickupHandler implements CollisionHandler {

    private final RectPool pool = new RectPool();

    @Override
    public void check(GameState state) {
        if (state.getPowerUps().isEmpty()) return;

        Rectangle shooterRect = pool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        state.getPowerUps().removeIf(pu -> {
            int sz = pu.getSize();
            Rectangle pr = pool.b(pu.getX() - sz / 2, pu.getY() - sz / 2, sz, sz);
            if (shooterRect.intersects(pr)) { applyPowerUp(state, pu.getType()); return true; }
            return false;
        });
    }

    private void applyPowerUp(GameState state, PowerUp.PowerUpType type) {
        switch (type) {
            case RAPID_FIRE:    state.activateRapidFire(5000); break;
            case EXTRA_LIFE:    state.addLife(); break;
            case SHIELD_REPAIR:
                List<Shield> shields = state.getShields();
                synchronized (shields) { for (Shield s : shields) s.repair(); }
                break;
        }
    }
}