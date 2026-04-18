package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;
import spaceinvaders.entities.Shield;

import java.util.ArrayList;
import java.util.List;

/**
 * WaveSpawnSystem — spawns the next wave grid when the fleet is cleared.
 * Includes all 5 invader types (GRUNT, SOLDIER, ELITE, PHANTOM, TITAN)
 * assigned by row position. Shields only spawn on wave 1 and only when
 * power-up drops are enabled (i.e. not in Classic mode).
 */
public final class WaveSpawnSystem implements ActorSystem {

    private static final int GRID_COLS    = 8;
    private static final int INVADER_SIZE = 40;
    private static final int COL_SPACING  = 56;
    private static final int ROW_SPACING  = 56;
    private static final int SHIELD_COUNT = 4;
    private static final int SHIELD_WIDTH = 60;
    private static final int SHIELD_HEIGHT= 20;

    @Override
    public void update(GameState state) {
        if (!state.getInvaders().isEmpty()) return;

        state.rwLock.writeLock().lock();
        try {
            if (!state.getInvaders().isEmpty()) return;

            state.incrementWave();
            state.triggerWaveAnnouncement(state.getWave());

            List<spaceinvaders.entities.EnemyBullet> eb = state.getEnemyBullets();
            synchronized (eb) { eb.clear(); }
            state.setInvaderDirection(1);

            if (state.getWave() == 1 && state.isPowerUpDropsEnabled()) spawnShields(state);
            spawnWaveInvaders(state);
        } finally {
            state.rwLock.writeLock().unlock();
        }
    }

    private void spawnWaveInvaders(GameState state) {
        int rows   = Math.min(2 + state.getWave(), 6);
        int gridW  = (GRID_COLS - 1) * COL_SPACING + INVADER_SIZE;
        int startX = (state.getPanelWidth() - gridW) / 2;
        int startY = 60;

        List<Invader> newInvaders = new ArrayList<>(rows * GRID_COLS);
        for (int row = 0; row < rows; row++) {
            Invader.InvaderType type = getTypeForRow(row, rows);
            for (int col = 0; col < GRID_COLS; col++) {
                newInvaders.add(new Invader(
                        startX + col * COL_SPACING, startY + row * ROW_SPACING,
                        INVADER_SIZE, type));
            }
        }
        state.getInvaders().addAll(newInvaders);
    }

    private void spawnShields(GameState state) {
        List<Shield> shields = state.getShields();
        synchronized (shields) {
            shields.clear();
            int shieldY = state.getPanelHeight() - state.getShooterHeight() - 100;
            int panelW = state.getPanelWidth();
            for (int i = 0; i < SHIELD_COUNT; i++) {
                int slotX = (panelW / (SHIELD_COUNT + 1)) * (i + 1) - SHIELD_WIDTH / 2;
                shields.add(new Shield(slotX, shieldY, SHIELD_WIDTH, SHIELD_HEIGHT));
            }
        }
    }

    private Invader.InvaderType getTypeForRow(int row, int totalRows) {
        if (totalRows <= 1) return Invader.InvaderType.TITAN;
        float pos = (float) row / (totalRows - 1);
        if (pos <= 0.15f) return Invader.InvaderType.TITAN;
        if (pos <= 0.40f) return Invader.InvaderType.PHANTOM;
        if (pos <= 0.60f) return Invader.InvaderType.ELITE;
        if (pos <= 0.80f) return Invader.InvaderType.SOLDIER;
        return Invader.InvaderType.GRUNT;
    }
}
