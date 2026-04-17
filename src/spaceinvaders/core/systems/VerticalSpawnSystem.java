package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;
import spaceinvaders.entities.Shield;

import java.util.List;

/**
 * VerticalSpawnSystem — Classic mode spawner.
 *
 * Each tick there is a small random chance to spawn one invader at a random
 * X position at y=0. They fall straight down under InvaderMovementSystem
 * (which switches to vertical-fall mode when waves are disabled).
 *
 * Also lazily spawns shields on the first tick if none exist and power-up
 * drops are enabled, mirroring the shield setup that WaveSpawnSystem does
 * for Clusters on wave 1.
 */
public final class VerticalSpawnSystem implements ActorSystem {

    private static final int INVADER_SIZE     = 48;
    private static final int SPAWN_CHANCE     = 2;
    private static final int SPAWN_DENOMINATOR= 100;
    private static final int SHIELD_COUNT     = 4;
    private static final int SHIELD_WIDTH     = 60;
    private static final int SHIELD_HEIGHT    = 20;

    @Override
    public void update(GameState state) {
        if (state.isWavesEnabled()) return;

        ensureShields(state);

        double mult = state.getDifficulty().getEnemyFireMult();
        int roll = state.getRandom().nextInt(SPAWN_DENOMINATOR);
        if (roll < SPAWN_CHANCE * Math.max(1.0, mult)) {
            int panelW = state.getPanelWidth();
            int maxX   = Math.max(1, panelW - INVADER_SIZE);
            int x      = state.getRandom().nextInt(maxX);
            Invader.InvaderType[] types = Invader.InvaderType.values();
            Invader.InvaderType type = types[state.getRandom().nextInt(types.length)];
            state.getInvaders().add(new Invader(x, 0, INVADER_SIZE, type));
        }
    }

    private void ensureShields(GameState state) {
        if (!state.isPowerUpDropsEnabled()) return;
        List<Shield> shields = state.getShields();
        synchronized (shields) {
            if (!shields.isEmpty()) return;
            int shieldY = state.getPanelHeight() - state.getShooterHeight() - 100;
            int panelW  = state.getPanelWidth();
            for (int i = 0; i < SHIELD_COUNT; i++) {
                int slotX = (panelW / (SHIELD_COUNT + 1)) * (i + 1) - SHIELD_WIDTH / 2;
                shields.add(new Shield(slotX, shieldY, SHIELD_WIDTH, SHIELD_HEIGHT));
            }
        }
    }
}
