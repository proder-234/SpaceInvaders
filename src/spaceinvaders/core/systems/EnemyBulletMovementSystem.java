package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.EnemyBullet;

import java.util.Iterator;
import java.util.List;

public final class EnemyBulletMovementSystem implements ActorSystem {

    @Override
    public void update(GameState state) {
        List<EnemyBullet> eb = state.getEnemyBullets();
        synchronized (eb) {
            if (eb.isEmpty()) return;
            int panelH = state.getPanelHeight();
            Iterator<EnemyBullet> it = eb.iterator();
            while (it.hasNext()) {
                EnemyBullet b = it.next();
                int newY = b.getY() + b.getSpeed();
                if (newY > panelH) it.remove();
                else b.setY(newY);
            }
        }
    }
}