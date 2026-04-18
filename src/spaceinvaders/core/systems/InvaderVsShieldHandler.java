package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public final class InvaderVsShieldHandler implements CollisionHandler {

    private final RectPool pool = new RectPool();

    @Override
    public void check(GameState state) {
        List<Shield>  shields  = state.getShields();
        List<Invader> invaders = state.getInvaders();
        if (invaders.isEmpty()) return;

        ArrayList<Shield> toRemove = null;
        synchronized (shields) {
            if (shields.isEmpty()) return;
            for (int i = 0, n = shields.size(); i < n; i++) {
                Shield s = shields.get(i);
                Rectangle sr = pool.a(s.getX(), s.getY(), s.getWidth(), s.getHeight());
                for (Invader inv : invaders) {
                    int sz = inv.getSize();
                    Rectangle ir = pool.b(inv.getX(), inv.getY(), sz, sz);
                    if (sr.intersects(ir)) {
                        if (toRemove == null) toRemove = new ArrayList<>(2);
                        toRemove.add(s);
                        break;
                    }
                }
            }
            if (toRemove != null) shields.removeAll(toRemove);
        }
    }
}