package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.EnemyBullet;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.*;

public final class EnemyBulletVsShieldHandler implements CollisionHandler {

    private final RectPool pool = new RectPool();
    private final ArrayList<EnemyBullet> ebSnap = new ArrayList<>(16);

    @Override
    public void check(GameState state) {
        List<EnemyBullet> eb      = state.getEnemyBullets();
        List<Shield>      shields = state.getShields();

        synchronized (eb) {
            if (eb.isEmpty()) return;
            ebSnap.clear(); ebSnap.addAll(eb);
        }

        ArrayList<EnemyBullet> bulletsToRemove = null;
        Set<Shield>            shieldsToRemove = null;

        synchronized (shields) {
            if (shields.isEmpty()) return;
            for (int i = 0, n = ebSnap.size(); i < n; i++) {
                EnemyBullet b = ebSnap.get(i);
                Rectangle br = pool.a(b.getX() - 3, b.getY(), 6, 10);
                for (int j = 0, m = shields.size(); j < m; j++) {
                    Shield s = shields.get(j);
                    if (shieldsToRemove != null && shieldsToRemove.contains(s)) continue;
                    Rectangle sr = pool.b(s.getX(), s.getY(), s.getWidth(), s.getHeight());
                    if (br.intersects(sr)) {
                        if (bulletsToRemove == null) bulletsToRemove = new ArrayList<>(2);
                        bulletsToRemove.add(b);
                        s.hit();
                        if (s.isDestroyed()) {
                            if (shieldsToRemove == null)
                                shieldsToRemove = Collections.newSetFromMap(new IdentityHashMap<>(4));
                            shieldsToRemove.add(s);
                        }
                        break;
                    }
                }
            }
            if (shieldsToRemove != null) shields.removeAll(shieldsToRemove);
        }
        if (bulletsToRemove != null) { synchronized (eb) { eb.removeAll(bulletsToRemove); } }
    }
}