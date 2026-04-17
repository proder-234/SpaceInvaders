package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.EnemyBullet;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public final class EnemyBulletVsShooterHandler implements CollisionHandler {

    private final RectPool pool = new RectPool();
    private final ArrayList<EnemyBullet> snapshot = new ArrayList<>(16);

    @Override
    public void check(GameState state) {
        List<EnemyBullet> eb = state.getEnemyBullets();
        synchronized (eb) {
            if (eb.isEmpty()) return;
            snapshot.clear();
            snapshot.addAll(eb);
        }

        Rectangle shooterRect = pool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        ArrayList<EnemyBullet> toRemove = null;
        for (int i = 0, n = snapshot.size(); i < n; i++) {
            EnemyBullet b = snapshot.get(i);
            Rectangle br = pool.b(b.getX() - 3, b.getY(), 6, 10);
            if (shooterRect.intersects(br)) {
                state.loseLife();
                state.triggerScreenShake(300);
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(b);
            }
        }
        if (toRemove != null) { synchronized (eb) { eb.removeAll(toRemove); } }
    }
}