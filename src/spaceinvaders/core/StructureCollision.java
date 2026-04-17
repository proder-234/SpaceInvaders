package spaceinvaders.core;

import spaceinvaders.core.systems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * StructureCollision-Thread — ~30 Hz.
 *
 * Handles slower-frequency structure collisions: shields, power-up pickups,
 * and score submission. Runs at 30 Hz (vs EntityCollision at 60 Hz) to
 * halve CPU draw for these lower-urgency checks.
 */
public class StructureCollision extends Thread {

    private static final long TICK_MS = 33; // ~30 Hz

    private final GameState state;
    private final List<CollisionHandler> handlers;
    private volatile boolean running = true;

    public StructureCollision(GameState state) {
        super("StructureCollision-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY - 1);

        List<CollisionHandler> defaults = new ArrayList<>(5);
        defaults.add(state.getPlayerBulletSystem().shieldHandler());    // player bullet vs shield
        defaults.add(state.getEnemyBulletSystem().shieldHandler());     // enemy bullet vs shield
        defaults.add(state.getInvaderBulletSystem().shieldHandler());   // invader vs shield
        defaults.add(state.getPowerUpSystem());                          // power-up pickup
        defaults.add(new ScoreSubmissionHandler());
        this.handlers = Collections.unmodifiableList(defaults);
    }

    @Override
    public void run() {
        long lastTick = System.currentTimeMillis();
        while (running) {
            long now = System.currentTimeMillis();
            long elapsed = now - lastTick;
            if (elapsed >= TICK_MS) {
                if (state.isAlive() && !state.isPaused() && !state.isInTitleScreen()) {
                    state.rwLock.readLock().lock();
                    try {
                        for (int i = 0, n = handlers.size(); i < n; i++) {
                            handlers.get(i).check(state);
                        }
                    } finally {
                        state.rwLock.readLock().unlock();
                    }
                }
                lastTick = now;
            } else {
                try { Thread.sleep(TICK_MS - elapsed); }
                catch (InterruptedException e) { break; }
            }
        }
    }

    public void stopThread() { running = false; }
}
