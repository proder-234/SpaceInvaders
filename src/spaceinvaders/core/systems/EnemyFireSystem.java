package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.EnemyBullet;
import spaceinvaders.entities.Invader;

import java.util.ArrayList;
import java.util.List;

public final class EnemyFireSystem implements ActorSystem {

    private static final int BASE_ENEMY_FIRE_CHANCE  = 1;
    private static final int BASE_ENEMY_BULLET_SPEED = 3;

    @Override
    public void update(GameState state) {
        if (!state.isEnemyFireEnabled()) return;

        List<Invader> invaders = state.getInvaders();
        if (invaders.isEmpty()) return;

        int diff = getDifficultyLevel(state);
        int fireChance  = (int) ((BASE_ENEMY_FIRE_CHANCE + (diff - 1)) * state.getDifficulty().getEnemyFireMult());
        int bulletSpeed = (int) Math.max(2, (BASE_ENEMY_BULLET_SPEED + (diff - 1)) * state.getDifficulty().getEnemySpeedMult());

        List<EnemyBullet> toAdd = null;
        for (Invader inv : invaders) {
            if (state.getRandom().nextInt(1000) < fireChance) {
                if (toAdd == null) toAdd = new ArrayList<>(2);
                toAdd.add(new EnemyBullet(inv.getX() + inv.getSize() / 2, inv.getY() + inv.getSize(), bulletSpeed));
            }
        }
        if (toAdd != null) {
            List<EnemyBullet> eb = state.getEnemyBullets();
            synchronized (eb) { eb.addAll(toAdd); }
        }
    }

    private static int getDifficultyLevel(GameState state) {
        int s = state.getScore();
        if (s >= 500) return 5;
        if (s >= 300) return 4;
        if (s >= 150) return 3;
        if (s >= 50)  return 2;
        return 1;
    }
}
