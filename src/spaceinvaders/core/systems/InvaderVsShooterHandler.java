package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;

import java.awt.Rectangle;
import java.util.ArrayList;

public final class InvaderVsShooterHandler implements CollisionHandler {

    private final RectPool pool = new RectPool();

    @Override
    public void check(GameState state) {
        if (state.getInvaders().isEmpty()) return;

        Rectangle shooterRect = pool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        ArrayList<Invader> toRemove = null;
        for (Invader inv : state.getInvaders()) {
            int sz = inv.getSize();
            Rectangle ir = pool.b(inv.getX(), inv.getY(), sz, sz);
            if (shooterRect.intersects(ir)) {
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(inv);
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }
}